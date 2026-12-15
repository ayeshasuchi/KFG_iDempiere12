package org.sysnova.process;

import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 * VATSyncProcess – Incremental KFG → VAT iDempiere Data Synchronisation
 *
 * PURPOSE
 * -------
 * Pushes KFG business data into the Bangladesh VAT iDempiere instance so that
 * Mushak reports (VAT returns) can be generated automatically on the VAT side.
 *
 * ARCHITECTURE
 * ------------
 * Part 1  – Business Identification  : direct JDBC write to VAT DB
 *            Creates VAT M_Warehouse (one per KFG Org) and VAT M_Locator
 *            (one per KFG Warehouse) so that later transaction parts can
 *            resolve WarehouseValue / LocatorValue lookups.
 *
 * Parts 2-15 – REST API calls to http://172.16.9.50:8083/api/v1/...
 *            The VAT REST API runs the full iDempiere model layer, so every
 *            POST triggers document completion, accounting, and stock movement
 *            inside the VAT instance — not just a raw INSERT.
 *
 * ORG MAPPING
 * -----------
 * KFG AD_OrgInfo.vatid  ←matches→  VAT AD_OrgInfo.taxid
 *     → resolves to VAT AD_Org.Value  (used as "OrgValue" in every REST JSON)
 *     → KFG AD_Org.Name              (used as "WarehouseValue" in REST JSON)
 * Both maps are built once at startup while the VAT JDBC connection is open.
 * Transactions whose org has no VAT mapping are skipped with a log entry.
 *
 * INCREMENTAL STRATEGY
 * --------------------
 * Each entity has its own AD_SysConfig key (VAT_SYNC_<ENTITY>_LASTRUN).
 *   First run  : key absent → lastRun = epoch (1970-01-01) → all records synced
 *   Next runs  : lastRun = timestamp of last successful run → only new records
 *   On success : lastRun saved = run-start time (not run-end, avoids gaps)
 *   Force full : DELETE FROM AD_SysConfig WHERE name='VAT_SYNC_XX_LASTRUN'
 *
 * Production Parts (4, 5, 7) additionally require movementdate >= PROD_SYNC_FROM
 * to avoid sending historical data before a chosen cutoff date.
 *
 * MASTER DATA (BP, Product)
 * -------------------------
 * Uses PATCH /update/{code} first; falls back to POST /add on 404.
 * This gives true upsert behaviour and is safe to re-run.
 *
 * TRANSACTIONS (all others)
 * -------------------------
 * Uses POST /add only, filtered by created > lastRun (not updated > lastRun).
 * This prevents the same document being re-sent on incremental runs even if
 * a field is edited after completion.
 */
public class VATSyncProcess extends SvrProcess {

    // ─────────────────────────────────────────────────────────────────────────
    // VAT JDBC connection details  (Part 1 – direct DB write only)
    // ─────────────────────────────────────────────────────────────────────────
    private static final String VAT_DB_URL    = "jdbc:postgresql://172.16.9.50:7570/sysnova_vat";
    private static final String VAT_DB_USER   = "adempiere";
    private static final String VAT_DB_PASS   = "Sysn0v@vat";
    /** AD_Client_ID of the KaziFarmsGroup tenant in the VAT iDempiere instance. */
    private static final int    VAT_CLIENT_ID = 1000000;

    // ─────────────────────────────────────────────────────────────────────────
    // VAT REST API base URL and credentials  (Parts 2-15)
    // ─────────────────────────────────────────────────────────────────────────
    private static final String VAT_API_BASE   = "http://172.16.9.50:8083/api/v1";
    private static final String VAT_API_USER   = "adempiere";
    private static final String VAT_API_PASS   = "adempiere";
    /** ClientName field sent in the REST auth token request. */
    private static final String VAT_API_CLIENT = "Tenant";

    // ─────────────────────────────────────────────────────────────────────────
    // AD_SysConfig keys – one per entity, used to store the last-run timestamp.
    // All keys follow the pattern  VAT_SYNC_<ENTITY>_LASTRUN.
    // ─────────────────────────────────────────────────────────────────────────
    private static final String CFG_BI   = "VAT_SYNC_BI_LASTRUN";    // Part 1  Business Identification
    private static final String CFG_BP   = "VAT_SYNC_BP_LASTRUN";    // Part 2  Business Partner
    private static final String CFG_PROD = "VAT_SYNC_PROD_LASTRUN";  // Part 3  Product
    private static final String CFG_CMM  = "VAT_SYNC_CMM_LASTRUN";   // Part 4  Contractual Production Issue
    private static final String CFG_CMP  = "VAT_SYNC_CMP_LASTRUN";   // Part 5  Contractual Production Receive
    private static final String CFG_PI   = "VAT_SYNC_PI_LASTRUN";    // Part 6  Physical Inventory
    private static final String CFG_MMP  = "VAT_SYNC_MMP_LASTRUN";   // Part 7  Production (internal)
    private static final String CFG_IU44 = "VAT_SYNC_IU44_LASTRUN";  // Part 8  Disposal – Unused Input
    private static final String CFG_IU45 = "VAT_SYNC_IU45_LASTRUN";  // Part 9  Disposal – Damaged Goods
    private static final String CFG_IU46 = "VAT_SYNC_IU46_LASTRUN";  // Part 10 Waste / By-product Disposal
    private static final String CFG_APP  = "VAT_SYNC_APP_LASTRUN";   // Part 11 Payment to Supplier
    private static final String CFG_VDSA = "VAT_SYNC_VDSA_LASTRUN";  // Part 12 VDS Approval
    private static final String CFG_VDSP = "VAT_SYNC_VDSP_LASTRUN";  // Part 13 VDS Payment
    private static final String CFG_VDSS = "VAT_SYNC_VDSS_LASTRUN";  // Part 14 VDS On Sales
    private static final String CFG_TDT  = "VAT_SYNC_TDT_LASTRUN";   // Part 15 Treasury Deposit

    /**
     * Hard cutoff date for production-related parts (4, 5, 7).
     * Only transactions with movementdate >= this value are synced.
     * This prevents sending years of historical manufacturing data on the first run.
     * Change this date when historical data needs to be included.
     */
    private static final String PROD_SYNC_FROM = "2026-01-01";

    /** Timestamp string used when no AD_SysConfig entry exists (→ full sync). */
    private static final String EPOCH  = "1970-01-01 00:00:00";
    private static final String TS_FMT = "yyyy-MM-dd HH:mm:ss";
    private static final String DT_FMT = "yyyy-MM-dd";

    // ─────────────────────────────────────────────────────────────────────────
    // Instance state – created fresh for each process run
    // ─────────────────────────────────────────────────────────────────────────

    /** Open JDBC connection to the VAT PostgreSQL database (Part 1 only). */
    private Connection vatConn    = null;

    /** Bearer token obtained from POST /api/v1/auth/tokens (Parts 2-15). */
    private String     vatToken   = null;

    /** Total records successfully sent to VAT (across all parts). */
    private int        syncCount  = 0;

    /** Total per-record errors encountered (a single error does not stop the run). */
    private int        errorCount = 0;

    /**
     * Runtime lookup: KFG AD_Org_ID → VAT AD_Org.Value
     * Built once from: KFG AD_OrgInfo.vatid ←→ VAT AD_OrgInfo.taxid
     * Used as "OrgValue" field in every REST JSON payload.
     */
    private final Map<Integer, String> kfgOrgToVATOrgValue = new HashMap<>();

    /**
     * Runtime lookup: KFG AD_Org_ID → KFG AD_Org.Name
     * KFG Org.Name equals the VAT M_Warehouse.Name created in Part 1.
     * Used as "WarehouseValue" field in transaction REST JSON payloads.
     */
    private final Map<Integer, String> kfgOrgToName = new HashMap<>();

    // ─────────────────────────────────────────────────────────────────────────
    // SvrProcess overrides
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    protected void prepare() {
        /* No process parameters defined; log unexpected ones for diagnostics. */
        for (ProcessInfoParameter p : getParameter())
            log.log(Level.WARNING, "Unknown Parameter: " + p.getParameterName());
    }

    /**
     * Main entry point.  Execution order:
     *   1. Open VAT JDBC connection
     *   2. Build org mapping cache (KFG org ↔ VAT org)
     *   3. Part 1  – Business Identification (JDBC write)
     *   4. Close VAT JDBC connection
     *   5. Authenticate with VAT REST API → get Bearer token
     *   6. Parts 2-15 – sync each entity via REST (one failure does not stop others)
     */
    @Override
    protected String doIt() throws Exception {
        int       kfgClientId = Env.getAD_Client_ID(Env.getCtx());
        Timestamp runStart    = new Timestamp(System.currentTimeMillis());

        /* ── Part 1: Business Identification (JDBC) ─────────────────────────── */
        try {
            vatConn = openVATConnection();
            vatConn.setAutoCommit(false);
            buildOrgMappings(kfgClientId);        // populate kfgOrgTo* maps
            syncBusinessIdentification(kfgClientId);
        } catch (Exception e) {
            rollbackVAT();
            log.log(Level.SEVERE, "BI sync error", e);
        } finally {
            closeVATConnection();                 // always close JDBC after Part 1
        }

        /* ── Parts 2-15: REST API ───────────────────────────────────────────── */
        try {
            vatToken = getVATToken();             // POST /auth/tokens → Bearer token
        } catch (Exception e) {
            log.log(Level.SEVERE, "Could not authenticate with VAT REST API", e);
            return "VAT Sync: BI done. REST auth failed – see log.";
        }

        /* Each runPart() call is isolated: one part failing does NOT stop others. */
        runPart(CFG_BP,   runStart, () -> syncBusinessPartner(kfgClientId, runStart));
        runPart(CFG_PROD, runStart, () -> syncProduct(kfgClientId, runStart));
        /*
         * ── PARTS 4 & 5 DISABLED ─────────────────────────────────────────────────
         *
         * KFG (KaziFarmsGroup) does NOT use contractual / subcontract manufacturing.
         * "Contractual Production" means the finished goods are manufactured by an
         * external party (subcontractor / toll manufacturer) on behalf of the company.
         * In that model, a BPartner is assigned to the M_Production record to identify
         * the external producer, and the VAT system tracks both the raw-material issue
         * to the subcontractor (Mushak 4.2) and the finished-good receipt from them
         * (Mushak 4.3).
         *
         * In KFG all manufacturing is done in-house.  No M_Production record in KFG
         * has an external c_bpartner_id, and the PP_Cost_Collector table also has
         * issubcontracting = NULL / 'N' for every row.  Sending data to the VAT
         * contractual endpoints would therefore produce empty or incorrect records.
         *
         * These two sync methods (Parts 4 and 5) are retained in the codebase as a
         * complete reference implementation so they can be re-enabled instantly if
         * KFG introduces subcontract manufacturing in the future.  To re-enable,
         * simply uncomment the two runPart() calls below.
         *
         *   runPart(CFG_CMM, runStart, () -> syncContractualProductionIssue(kfgClientId, runStart));
         *   runPart(CFG_CMP, runStart, () -> syncContractualProductionReceive(kfgClientId, runStart));
         * ─────────────────────────────────────────────────────────────────────────
         */
        /*
         * ── PART 6 DISABLED ──────────────────────────────────────────────────────
         *
         * KFG does not record Physical Inventory adjustments through the iDempiere
         * Physical Inventory window (M_Inventory with DocType "Physical Inventory").
         * Stock counts in KFG are managed through a separate internal process and
         * are not yet mapped to VAT Mushak reporting.  Sending empty or unverified
         * inventory adjustment records to the VAT system would create incorrect
         * Mushak entries, so this part is kept disabled until KFG's physical
         * inventory process is formally connected to the VAT workflow.
         *
         * To re-enable when KFG starts using the Physical Inventory window:
         *   runPart(CFG_PI, runStart, () -> syncPhysicalInventory(kfgClientId, runStart));
         * ─────────────────────────────────────────────────────────────────────────
         */
        runPart(CFG_MMP,  runStart, () -> syncProduction(kfgClientId, runStart));
        runPart(CFG_IU44, runStart, () -> syncDisposalUnusedInput(kfgClientId, runStart));
        runPart(CFG_IU45, runStart, () -> syncDisposalDamagedGoods(kfgClientId, runStart));
        /*
         * ── PART 10 DISABLED ─────────────────────────────────────────────────────
         *
         * KFG does not currently raise inventory write-off documents for waste or
         * by-products.  Although the "Wastage Material" product category exists in
         * KFG, it has only 9 products and no Internal Use Inventory transactions
         * have been posted against it.  Enabling this part would produce zero
         * records in every run.  Re-enable when KFG starts posting waste write-offs
         * through the Internal Use Inventory window for Wastage Material products.
         *
         *   runPart(CFG_IU46, runStart, () -> syncWasteByProductDisposal(kfgClientId, runStart));
         * ─────────────────────────────────────────────────────────────────────────
         */
        runPart(CFG_APP,  runStart, () -> syncPaymentToSupplier(kfgClientId, runStart));
        /*
         * ── PART 12 DISABLED ─────────────────────────────────────────────────────
         *
         * VDS Approval entries are now generated automatically as part of Part 11
         * (syncPaymentToSupplier).  When a payment is successfully posted to the VAT
         * system, postVDSApprovalsForPayment() immediately queries the allocated invoices
         * that carry VDS tax and POSTs a /vdsapproval/add entry for each one.
         *
         * Running Part 12 as a separate step would cause duplicate VDS Approval records
         * in the VAT system for the same invoices.
         *
         * Original call (retained for reference):
         *   runPart(CFG_VDSA, runStart, () -> syncVDSApproval(kfgClientId, runStart));
         * ─────────────────────────────────────────────────────────────────────────
         */
        /*
         * ── PART 13 DISABLED ─────────────────────────────────────────────────────
         *
         * VDS Payment (challan) entries are now generated automatically as part of
         * Part 11 (syncPaymentToSupplier).  After a supplier payment is posted,
         * postVDSPaymentsForPayment() finds VDS challans whose lines reference an
         * invoice that is allocated to this payment, then POSTs each to /vdspayment/add.
         *
         * Running Part 13 as a separate step would cause duplicate VDS Payment records
         * in the VAT system.
         *
         * Original call (retained for reference):
         *   runPart(CFG_VDSP, runStart, () -> syncVDSPayment(kfgClientId, runStart));
         * ─────────────────────────────────────────────────────────────────────────
         */
        runPart(CFG_VDSS, runStart, () -> syncVDSOnSales(kfgClientId, runStart));
        runPart(CFG_TDT,  runStart, () -> syncTreasuryDeposit(kfgClientId, runStart));

        return "VAT Sync complete.  Synced: " + syncCount + "  Errors: " + errorCount;
    }

    /**
     * Executes one sync part in an isolated try-catch.
     * Saves lastRun timestamp only if the part completed with zero new errors.
     * A thrown exception increments errorCount and is logged, then swallowed
     * so that subsequent parts still run.
     */
    private void runPart(String cfgKey, Timestamp runStart, RunnableEx part) {
        int errBefore = errorCount;
        try {
            part.run();
            if (errorCount == errBefore)
                saveLastRun(Env.getAD_Client_ID(Env.getCtx()), cfgKey, runStart);
        } catch (Exception e) {
            errorCount++;
            log.log(Level.SEVERE, "Sync part " + cfgKey + " failed", e);
            addLog("ERROR in " + cfgKey + ": " + e.getMessage());
        }
    }

    /** Functional interface that allows checked exceptions (used with lambda). */
    @FunctionalInterface
    interface RunnableEx { void run() throws Exception; }


    // ═════════════════════════════════════════════════════════════════════════
    // PART 1 – Business Identification
    //
    // PURPOSE : Ensure that every KFG organisation and warehouse has a
    //           corresponding record in the VAT iDempiere before any
    //           transaction is sent.
    //
    // MAPPING :
    //   KFG AD_Org  (vatid ↔ VAT AD_OrgInfo.taxid)  → VAT M_Warehouse
    //   KFG M_Warehouse (one per org)                → VAT M_Locator
    //       VAT M_Warehouse.Name = KFG AD_Org.Name
    //       VAT M_Locator.Value  = KFG M_Warehouse.Value
    //
    // METHOD  : Direct JDBC — bypasses the REST API because these records
    //           must exist before any REST call can resolve OrgValue /
    //           WarehouseValue / LocatorValue.
    // ═════════════════════════════════════════════════════════════════════════

    private void syncBusinessIdentification(int kfgClientId) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, CFG_BI);
        addLog("Part 1 – Business Identification. Last run: " + lastRun);

        /*
         * Query KFG for all active orgs that have a vatid and whose org/orginfo/
         * warehouse records have changed since the last run.
         * Results are ordered by vatid → org → warehouse so we can detect
         * vatid changes in a single pass without a nested query.
         */
        String sql =
            "SELECT o.ad_org_id, o.value AS org_value, o.name AS org_name, " +
            "       oi.vatid, " +
            "       w.m_warehouse_id, w.value AS wh_value, w.name AS wh_name " +
            "FROM adempiere.ad_org o " +
            "JOIN adempiere.ad_orginfo oi ON oi.ad_org_id = o.ad_org_id " +
            "LEFT JOIN adempiere.m_warehouse w " +
            "       ON w.ad_org_id = o.ad_org_id AND w.isactive = 'Y' " +
            "WHERE o.ad_client_id = ? " +
            "  AND o.isactive = 'Y' AND o.ad_org_id > 0 " +
            "  AND NULLIF(trim(oi.vatid), '') IS NOT NULL AND trim(oi.vatid) <> '?' " +
            "  AND (o.created > ? OR o.updated > ? OR oi.updated > ? " +
            "       OR EXISTS (SELECT 1 FROM adempiere.m_warehouse ww " +
            "                  WHERE ww.ad_org_id = o.ad_org_id AND ww.isactive = 'Y' " +
            "                    AND (ww.created > ? OR ww.updated > ?))) " +
            "ORDER BY oi.vatid, o.ad_org_id, w.m_warehouse_id";

        PreparedStatement ps = null;
        ResultSet rs = null;
        /* Track the previous vatid/orgId to avoid repeated VAT DB lookups. */
        String lastVatId = null;
        int lastOrgId = 0;
        int vatBinOrgId = 0, vatWarehouseId = 0;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId);
            ps.setTimestamp(2, lastRun); ps.setTimestamp(3, lastRun);
            ps.setTimestamp(4, lastRun); ps.setTimestamp(5, lastRun);
            ps.setTimestamp(6, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String vatId    = rs.getString("vatid").trim();
                int    orgId    = rs.getInt("ad_org_id");
                String orgValue = rs.getString("org_value");
                String orgName  = rs.getString("org_name");
                int    whId     = rs.getInt("m_warehouse_id");
                String whValue  = rs.getString("wh_value");
                String whName   = rs.getString("wh_name");
                try {
                    /* Resolve the VAT BIN org once per unique vatid. */
                    if (!vatId.equals(lastVatId)) {
                        lastVatId = vatId; lastOrgId = 0;
                        vatBinOrgId = findVATBinOrg(vatId);
                        if (vatBinOrgId <= 0) {
                            addLog("SKIP – no VAT BIN org for vatid=" + vatId);
                            continue;
                        }
                    }
                    if (vatBinOrgId <= 0) continue;

                    /* Upsert VAT M_Warehouse once per KFG org. */
                    if (orgId != lastOrgId) {
                        lastOrgId = orgId;
                        vatWarehouseId = upsertVATWarehouse(vatBinOrgId, orgValue, orgName);
                        commitVAT();
                    }
                    if (vatWarehouseId <= 0) continue;

                    /* Upsert VAT M_Locator for each KFG warehouse under this org. */
                    if (!rs.wasNull() && whId > 0 && whValue != null) {
                        upsertVATLocator(vatBinOrgId, vatWarehouseId, whValue, whName);
                        commitVAT();
                    }
                } catch (Exception e) {
                    errorCount++;
                    addLog("ERROR org=" + orgValue + " wh=" + whValue + ": " + e.getMessage());
                    rollbackVAT();
                    vatConn.setAutoCommit(false);
                }
            }
        } finally { DB.close(rs, ps); }

        addLog("Part 1 done.");
        if (errorCount == 0)
            saveLastRun(kfgClientId, CFG_BI, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * Builds two in-memory lookup maps while the VAT JDBC connection is open.
     *
     *   kfgOrgToVATOrgValue : KFG AD_Org_ID  →  VAT AD_Org.Value
     *     Cross-DB match: KFG AD_OrgInfo.vatid  =  VAT AD_OrgInfo.taxid
     *     The resulting VAT Value is used as "OrgValue" in every REST payload.
     *
     *   kfgOrgToName        : KFG AD_Org_ID  →  KFG AD_Org.Name
     *     KFG Org.Name equals the Name used for the VAT M_Warehouse (Part 1).
     *     Used as "WarehouseValue" in transaction REST payloads.
     */
    private void buildOrgMappings(int kfgClientId) throws Exception {
        String kfgSql =
            "SELECT o.ad_org_id, oi.vatid, o.name " +
            "FROM adempiere.ad_org o " +
            "JOIN adempiere.ad_orginfo oi ON oi.ad_org_id = o.ad_org_id " +
            "WHERE o.ad_client_id = ? " +
            "  AND NULLIF(trim(oi.vatid),'') IS NOT NULL AND trim(oi.vatid) <> '?'";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(kfgSql, get_TrxName());
            ps.setInt(1, kfgClientId);
            rs = ps.executeQuery();
            while (rs.next()) {
                int    orgId   = rs.getInt(1);
                String vatid   = rs.getString(2).trim();
                String orgName = rs.getString(3);
                kfgOrgToName.put(orgId, orgName);
                if (!kfgOrgToVATOrgValue.containsKey(orgId)) {
                    /* For each KFG vatid, find the matching VAT org by taxid. */
                    String vatSql =
                        "SELECT o2.value FROM adempiere.ad_org o2 " +
                        "JOIN adempiere.ad_orginfo oi2 ON oi2.ad_org_id = o2.ad_org_id " +
                        "WHERE o2.ad_client_id = ? AND trim(oi2.taxid) = ? " +
                        "  AND o2.isactive = 'Y' LIMIT 1";
                    try (PreparedStatement vps = vatConn.prepareStatement(vatSql)) {
                        vps.setInt(1, VAT_CLIENT_ID); vps.setString(2, vatid);
                        try (ResultSet vrs = vps.executeQuery()) {
                            if (vrs.next()) kfgOrgToVATOrgValue.put(orgId, vrs.getString(1));
                        }
                    }
                }
            }
        } finally { DB.close(rs, ps); }
        addLog("Org map: " + kfgOrgToVATOrgValue.size() + " orgs resolved");
    }

    /**
     * Finds the VAT AD_Org_ID whose AD_OrgInfo.taxid matches kfgVatId.
     * Returns 0 if no matching BIN org exists in the VAT instance.
     */
    private int findVATBinOrg(String kfgVatId) throws SQLException {
        String sql =
            "SELECT oi.ad_org_id FROM adempiere.ad_orginfo oi " +
            "JOIN adempiere.ad_org o ON o.ad_org_id = oi.ad_org_id " +
            "WHERE o.ad_client_id = ? AND trim(oi.taxid) = ? " +
            "  AND o.isactive = 'Y' LIMIT 1";
        try (PreparedStatement ps = vatConn.prepareStatement(sql)) {
            ps.setInt(1, VAT_CLIENT_ID); ps.setString(2, kfgVatId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    /**
     * INSERT or SKIP VAT M_Warehouse for the given org.
     * Lookup key: ad_client_id + ad_org_id + name (=KFG Org.Name).
     * Returns the VAT M_Warehouse_ID (existing or newly created).
     */
    private int upsertVATWarehouse(int vatOrgId, String orgValue, String orgName) throws SQLException {
        String chk =
            "SELECT m_warehouse_id FROM adempiere.m_warehouse " +
            "WHERE ad_client_id=? AND ad_org_id=? AND name=? LIMIT 1";
        try (PreparedStatement ps = vatConn.prepareStatement(chk)) {
            ps.setInt(1, VAT_CLIENT_ID); ps.setInt(2, vatOrgId); ps.setString(3, orgName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) { syncCount++; return rs.getInt(1); }
            }
        }
        /* Not found — create a new warehouse. */
        int id = getNextVATId("M_Warehouse");
        Timestamp now = new Timestamp(System.currentTimeMillis());
        String ins =
            "INSERT INTO adempiere.m_warehouse " +
            "(m_warehouse_id,m_warehouse_uu,ad_client_id,ad_org_id,name," +
            " isactive,separator,created,createdby,updated,updatedby) " +
            "VALUES (?,?,?,?,?,'Y','*',?,100,?,100)";
        try (PreparedStatement ps = vatConn.prepareStatement(ins)) {
            ps.setInt(1, id); ps.setString(2, UUID.randomUUID().toString());
            ps.setInt(3, VAT_CLIENT_ID); ps.setInt(4, vatOrgId); ps.setString(5, orgName);
            ps.setTimestamp(6, now); ps.setTimestamp(7, now);
            ps.executeUpdate();
        }
        addLog("WH created: [" + orgValue + "] " + orgName + " → vatWH=" + id);
        syncCount++;
        return id;
    }

    /**
     * INSERT or SKIP VAT M_Locator for the given warehouse.
     * Lookup key: ad_client_id + m_warehouse_id + value (=KFG M_Warehouse.Value).
     * VAT M_Locator.Value = KFG M_Warehouse.Value, so transaction sync can
     * pass the KFG warehouse value directly as "LocatorValue" in REST payloads.
     */
    private void upsertVATLocator(int vatOrgId, int vatWhId, String whValue, String whName) throws SQLException {
        String chk =
            "SELECT m_locator_id FROM adempiere.m_locator " +
            "WHERE ad_client_id=? AND m_warehouse_id=? AND value=? LIMIT 1";
        try (PreparedStatement ps = vatConn.prepareStatement(chk)) {
            ps.setInt(1, VAT_CLIENT_ID); ps.setInt(2, vatWhId); ps.setString(3, whValue);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) { syncCount++; return; } }
        }
        /* Not found — create a new locator using the warehouse value as its code. */
        int id = getNextVATId("M_Locator");
        Timestamp now = new Timestamp(System.currentTimeMillis());
        String ins =
            "INSERT INTO adempiere.m_locator " +
            "(m_locator_id,m_locator_uu,ad_client_id,ad_org_id,m_warehouse_id," +
            " value,isactive,isdefault,priorityno,x,y,z,created,createdby,updated,updatedby) " +
            "VALUES (?,?,?,?,?,?,'Y','N',50,'','','',?,100,?,100)";
        try (PreparedStatement ps = vatConn.prepareStatement(ins)) {
            ps.setInt(1, id); ps.setString(2, UUID.randomUUID().toString());
            ps.setInt(3, VAT_CLIENT_ID); ps.setInt(4, vatOrgId); ps.setInt(5, vatWhId);
            ps.setString(6, whValue); ps.setTimestamp(7, now); ps.setTimestamp(8, now);
            ps.executeUpdate();
        }
        addLog("Locator created: [" + whValue + "] " + whName + " → vatLoc=" + id);
        syncCount++;
    }


    // ═════════════════════════════════════════════════════════════════════════
    // PART 2 – Business Partner
    //
    // SOURCE  : KFG C_BPartner + C_BPartner_Location + C_BP_BankAccount
    // FILTER  : created > lastRun OR updated > lastRun (master data → full upsert)
    // METHOD  : PATCH /businesspartner/update/{code}  →  200 = updated
    //           if 404 / 400  →  POST /businesspartner/add  →  201 = created
    // VAT API : /api/v1/businesspartner
    // ═════════════════════════════════════════════════════════════════════════

    private void syncBusinessPartner(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, CFG_BP);
        addLog("Part 2 – Business Partner. Last run: " + lastRun);
        int count = 0;

        /*
         * Fetch all BPs changed since lastRun together with their BP group.
         * Locations and bank accounts are fetched separately per BP to keep
         * the main result set small.
         */
        String sql =
            "SELECT bp.c_bpartner_id, bp.value, bp.name, bp.name2, bp.description, " +
            "       bp.taxid, bp.iscustomer, bp.isvendor, bp.isemployee, bp.isactive, " +
            "       bpg.value AS bpgroup_value " +
            "FROM adempiere.c_bpartner bp " +
            "JOIN adempiere.c_bp_group bpg ON bpg.c_bp_group_id = bp.c_bp_group_id " +
            "WHERE bp.ad_client_id = ? AND (bp.created > ? OR bp.updated > ?) " +
            "ORDER BY bp.c_bpartner_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId); ps.setTimestamp(2, lastRun); ps.setTimestamp(3, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                int    bpId    = rs.getInt("c_bpartner_id");
                String code    = rs.getString("value");
                boolean isCust = "Y".equals(rs.getString("iscustomer"));
                boolean isVend = "Y".equals(rs.getString("isvendor"));
                boolean isEmp  = "Y".equals(rs.getString("isemployee"));
                boolean isAct  = "Y".equals(rs.getString("isactive"));
                try {
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"Code\":").append(jv(code)).append(",");
                    json.append("\"Name\":").append(jv(rs.getString("name"))).append(",");
                    String name2 = rs.getString("name2");
                    if (name2 != null) json.append("\"Name2\":").append(jv(name2)).append(",");
                    String desc = rs.getString("description");
                    if (desc  != null) json.append("\"Description\":").append(jv(desc)).append(",");
                    json.append("\"BPGroupValue\":").append(jv(rs.getString("bpgroup_value"))).append(",");
                    json.append("\"IsCustomer\":").append(isCust).append(",");
                    json.append("\"IsVendor\":").append(isVend).append(",");
                    json.append("\"IsEmployee\":").append(isEmp).append(",");
                    json.append("\"IsActive\":").append(isAct).append(",");
                    String taxid = rs.getString("taxid");
                    if (taxid != null && !taxid.isBlank())
                        json.append("\"TaxID\":").append(jv(taxid)).append(",");
                    /* Include all active ship-to / bill-to locations. */
                    json.append("\"Locations\":").append(buildBPLocationsJson(bpId)).append(",");
                    /* Include all active bank accounts. */
                    json.append("\"BankAccounts\":").append(buildBPBankAccountsJson(bpId));
                    json.append("}");
                    /* Try update first; fall back to create if the BP doesn't exist in VAT yet. */
                    int rc = vatApiCall("PATCH", "/businesspartner/update/" + urlEncode(code), json.toString());
                    if (rc == 404 || rc == 400)
                        rc = vatApiCall("POST", "/businesspartner/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("BP error HTTP " + rc + " for " + code); }
                } catch (Exception e) { errorCount++; addLog("BP error " + code + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog("Part 2 done – Business Partners: " + count);
    }

    /** Builds the Locations JSON array for one BP (all active C_BPartner_Location rows). */
    private String buildBPLocationsJson(int bpId) {
        StringBuilder sb = new StringBuilder("[");
        String sql =
            "SELECT l.address1, l.address2, l.city, l.postal, c.countrycode, " +
            "       bpl.isshipto, bpl.isbillto " +
            "FROM adempiere.c_bpartner_location bpl " +
            "JOIN adempiere.c_location l ON l.c_location_id = bpl.c_location_id " +
            "JOIN adempiere.c_country  c ON c.c_country_id  = l.c_country_id " +
            "WHERE bpl.c_bpartner_id = ? AND bpl.isactive = 'Y'";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, bpId); rs = ps.executeQuery(); boolean first = true;
            while (rs.next()) {
                if (!first) sb.append(","); first = false;
                sb.append("{");
                sb.append("\"Address1\":").append(jv(rs.getString("address1"))).append(",");
                String a2 = rs.getString("address2");
                if (a2 != null) sb.append("\"Address2\":").append(jv(a2)).append(",");
                sb.append("\"CityName\":").append(jv(rs.getString("city"))).append(",");
                sb.append("\"Country\":").append(jv(rs.getString("countrycode"))).append(",");
                sb.append("\"IsShipTo\":").append("Y".equals(rs.getString("isshipto"))).append(",");
                sb.append("\"IsBillTo\":").append("Y".equals(rs.getString("isbillto")));
                sb.append("}");
            }
        } catch (Exception e) { log.log(Level.WARNING, "BP locations error", e); }
        finally { DB.close(rs, ps); }
        return sb.append("]").toString();
    }

    /** Builds the BankAccounts JSON array for one BP (all active C_BP_BankAccount rows). */
    private String buildBPBankAccountsJson(int bpId) {
        StringBuilder sb = new StringBuilder("[");
        String sql =
            "SELECT ba.a_name, ba.accountno, ba.iban, b.name AS bank_name " +
            "FROM adempiere.c_bp_bankaccount ba " +
            "JOIN adempiere.c_bank b ON b.c_bank_id = ba.c_bank_id " +
            "WHERE ba.c_bpartner_id = ? AND ba.isactive = 'Y'";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, bpId); rs = ps.executeQuery(); boolean first = true;
            while (rs.next()) {
                if (!first) sb.append(","); first = false;
                sb.append("{");
                sb.append("\"AccountName\":").append(jv(rs.getString("a_name"))).append(",");
                sb.append("\"AccountNo\":").append(jv(rs.getString("accountno"))).append(",");
                sb.append("\"BankValue\":").append(jv(rs.getString("bank_name")));
                String iban = rs.getString("iban");
                if (iban != null && !iban.isBlank()) sb.append(",\"IBAN\":").append(jv(iban));
                sb.append("}");
            }
        } catch (Exception e) { log.log(Level.WARNING, "BP bank accounts error", e); }
        finally { DB.close(rs, ps); }
        return sb.append("]").toString();
    }


    // ═════════════════════════════════════════════════════════════════════════
    // PART 3 – Product
    //
    // SOURCE  : KFG M_Product
    // FILTER  : created > lastRun OR updated > lastRun (master data → full upsert)
    // METHOD  : PATCH /product/update/{code}  →  200 = updated
    //           if 404 / 400  →  POST /product/add  →  201 = created
    // VAT API : /api/v1/product
    // ═════════════════════════════════════════════════════════════════════════

    private void syncProduct(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, CFG_PROD);
        addLog("Part 3 – Product. Last run: " + lastRun);
        int count = 0;
        String sql =
            "SELECT p.value, p.name, p.description, p.producttype, p.isactive, " +
            "       p.isstocked, p.ispurchased, p.issold, " +
            "       u.x12de355 AS uom_value, " +
            "       pc.value   AS category_value, " +
            "       tc.name    AS taxcategory_value " +
            "FROM adempiere.m_product p " +
            "JOIN adempiere.c_uom u              ON u.c_uom_id              = p.c_uom_id " +
            "JOIN adempiere.m_product_category pc ON pc.m_product_category_id = p.m_product_category_id " +
            "LEFT JOIN adempiere.c_taxcategory tc ON tc.c_taxcategory_id    = p.c_taxcategory_id " +
            "WHERE p.ad_client_id = ? AND (p.created > ? OR p.updated > ?) " +
            "ORDER BY p.m_product_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId); ps.setTimestamp(2, lastRun); ps.setTimestamp(3, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String code = rs.getString("value");
                try {
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"Code\":").append(jv(code)).append(",");
                    json.append("\"Name\":").append(jv(rs.getString("name"))).append(",");
                    String desc = rs.getString("description");
                    if (desc != null) json.append("\"Description\":").append(jv(desc)).append(",");
                    json.append("\"ProductType\":").append(jv(rs.getString("producttype"))).append(",");
                    json.append("\"UOMValue\":").append(jv(rs.getString("uom_value"))).append(",");
                    json.append("\"CategoryValue\":").append(jv(rs.getString("category_value"))).append(",");
                    String taxCat = rs.getString("taxcategory_value");
                    if (taxCat != null) json.append("\"TaxCategoryValue\":").append(jv(taxCat)).append(",");
                    json.append("\"IsStocked\":").append("Y".equals(rs.getString("isstocked"))).append(",");
                    json.append("\"IsPurchased\":").append("Y".equals(rs.getString("ispurchased"))).append(",");
                    json.append("\"IsSold\":").append("Y".equals(rs.getString("issold")));
                    json.append("}");
                    /* Try update first; fall back to create if the product doesn't exist in VAT yet. */
                    int rc = vatApiCall("PATCH", "/product/update/" + urlEncode(code), json.toString());
                    if (rc == 404 || rc == 400)
                        rc = vatApiCall("POST", "/product/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("Product error HTTP " + rc + " for " + code); }
                } catch (Exception e) { errorCount++; addLog("Product error " + code + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog("Part 3 done – Products: " + count);
    }


    // ═════════════════════════════════════════════════════════════════════════
    // PART 4 – Contractual Production Issue  *** DISABLED – NOT USED IN KFG ***
    //
    // WHY DISABLED:
    //   KFG does not use subcontract / toll manufacturing.  This part would send
    //   raw-material consumption records (Mushak 4.2 – "Input Issue to Contractor")
    //   to the VAT system, but KFG never issues materials to an external party.
    //   All production in KFG is carried out in-house by KaziFarmsGroup employees.
    //   This method is kept as a reference implementation for future use only.
    //
    // HOW IT WOULD WORK (when enabled):
    //   SOURCE 1 – Production Window (KFG M_Transaction  movementtype = 'P-')
    //     Linked via m_productionline → M_Production WHERE c_bpartner_id IS NOT NULL.
    //     One VAT issue document per M_Production.  Lines = all P- transactions for
    //     that production grouped by product + locator.
    //
    //   SOURCE 2 – Manufacturing / Cost Collector (PP_Cost_Collector type = '110')
    //     costcollectortype = '110' means "Component Issue" (raw material consumed).
    //     Grouped by PP_Order.  One VAT issue per order.  Lines = all type-110 rows
    //     for that order grouped by product + locator.
    //
    //   FILTER  : movementdate >= PROD_SYNC_FROM  AND  created > lastRun
    //   VAT API : POST /api/v1/contractualproductionissue/add   (Mushak 4.2)
    // ═════════════════════════════════════════════════════════════════════════

    private void syncContractualProductionIssue(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun  = loadLastRun(kfgClientId, CFG_CMM);
        Timestamp fromDate = Timestamp.valueOf(PROD_SYNC_FROM + " 00:00:00");
        addLog("Part 4 – Contractual Production Issue. From: " + PROD_SYNC_FROM + "  Last run: " + lastRun);
        int count = 0;

        /* ── Source 1: M_Production window (P- transactions) ─────────────────
         * DISTINCT on m_production_id so we send one issue per production,
         * even if multiple P- transactions exist for it.
         */
        String sql =
            "SELECT DISTINCT mp.m_production_id, mp.documentno, mp.movementdate, " +
            "       mp.ad_org_id, mp.description, bp.value AS bp_value " +
            "FROM adempiere.m_transaction mt " +
            "JOIN adempiere.m_productionline mpl ON mpl.m_productionline_id = mt.m_productionline_id " +
            "JOIN adempiere.m_production mp      ON mp.m_production_id      = mpl.m_production_id " +
            "LEFT JOIN adempiere.c_bpartner bp   ON bp.c_bpartner_id        = mp.c_bpartner_id " +
            "WHERE mt.ad_client_id = ? " +
            "  AND mt.movementtype = 'P-' " +
            "  AND mt.movementdate >= ? " +     // hard cutoff – never go before PROD_SYNC_FROM
            "  AND mt.created > ? " +           // incremental – only new since last run
            "ORDER BY mp.m_production_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId);
            ps.setTimestamp(2, fromDate);
            ps.setTimestamp(3, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                int    prodId = rs.getInt("m_production_id");
                String docNo  = rs.getString("documentno");
                int    orgId  = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP CMM " + docNo + " – no VAT org"); continue; }
                    String whName = kfgOrgToName.get(orgId); // = VAT M_Warehouse.Name
                    String lines  = buildProductionIssueLines(prodId);
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"MovementDate\":").append(jv(fmtDate(rs.getTimestamp("movementdate"))));
                    if (whName != null) json.append(",\"WarehouseValue\":").append(jv(whName));
                    String bp = rs.getString("bp_value");
                    if (bp != null) json.append(",\"BPartnerValue\":").append(jv(bp));
                    String desc = rs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append(",\"Lines\":").append(lines);
                    json.append("}");
                    int rc = vatApiCall("POST", "/contractualproductionissue/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("CMM error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("CMM error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }

        /* ── Source 2: Manufacturing / Cost Collector (type=110 = Component Issue)
         * Group all type-110 entries by PP_Order so each order becomes one
         * VAT issue record with multiple component lines.
         */
        String ccHdrSql =
            "SELECT po.pp_order_id, po.documentno, pcc.ad_org_id, " +
            "       MIN(pcc.movementdate) AS movementdate " +
            "FROM adempiere.pp_cost_collector pcc " +
            "JOIN adempiere.pp_order po ON po.pp_order_id = pcc.pp_order_id " +
            "WHERE pcc.ad_client_id = ? AND pcc.costcollectortype = '110' " +
            "  AND pcc.docstatus = 'CO' " +
            "  AND pcc.movementdate >= ? AND pcc.created > ? " +
            "GROUP BY po.pp_order_id, po.documentno, pcc.ad_org_id " +
            "ORDER BY po.pp_order_id";
        PreparedStatement ccPs = null; ResultSet ccRs = null;
        try {
            ccPs = DB.prepareStatement(ccHdrSql, get_TrxName());
            ccPs.setInt(1, kfgClientId);
            ccPs.setTimestamp(2, fromDate);
            ccPs.setTimestamp(3, lastRun);
            ccRs = ccPs.executeQuery();
            while (ccRs.next()) {
                int    ppOrderId = ccRs.getInt("pp_order_id");
                String docNo     = ccRs.getString("documentno");
                int    orgId     = ccRs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP CC-Issue " + docNo + " – no VAT org"); continue; }
                    String whName = kfgOrgToName.get(orgId);
                    String lines  = buildCCIssueLines(ppOrderId);
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"MovementDate\":").append(jv(fmtDate(ccRs.getTimestamp("movementdate"))));
                    if (whName != null) json.append(",\"WarehouseValue\":").append(jv(whName));
                    json.append(",\"Lines\":").append(lines);
                    json.append("}");
                    int rc = vatApiCall("POST", "/contractualproductionissue/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("CC-Issue error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("CC-Issue error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(ccRs, ccPs); }

        addLog("Part 4 done – Production Issue: " + count);
    }

    /**
     * Builds issue lines for one M_Production document.
     * Aggregates all P- M_Transaction rows for this production by product and locator.
     * LocatorValue = KFG M_Warehouse.Value (VAT M_Locator.Value set in Part 1).
     */
    private String buildProductionIssueLines(int mProductionId) {
        StringBuilder sb = new StringBuilder("[");
        String sql =
            "SELECT p.value AS prod_value, ABS(SUM(mt.movementqty)) AS qty, " +
            "       w.value AS wh_value " +
            "FROM adempiere.m_transaction mt " +
            "JOIN adempiere.m_productionline mpl ON mpl.m_productionline_id = mt.m_productionline_id " +
            "JOIN adempiere.m_product p          ON p.m_product_id           = mt.m_product_id " +
            "LEFT JOIN adempiere.m_locator loc   ON loc.m_locator_id         = mt.m_locator_id " +
            "LEFT JOIN adempiere.m_warehouse w   ON w.m_warehouse_id         = loc.m_warehouse_id " +
            "WHERE mpl.m_production_id = ? AND mt.movementtype = 'P-' " +
            "GROUP BY p.value, w.value ORDER BY p.value";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, mProductionId); rs = ps.executeQuery(); boolean first = true;
            while (rs.next()) {
                if (!first) sb.append(","); first = false;
                sb.append("{");
                sb.append("\"ProductValue\":").append(jv(rs.getString("prod_value"))).append(",");
                sb.append("\"MovementQty\":").append(jn(rs.getBigDecimal("qty")));
                String wh = rs.getString("wh_value");
                if (wh != null) sb.append(",\"LocatorValue\":").append(jv(wh));
                sb.append("}");
            }
        } catch (Exception e) { log.log(Level.WARNING, "Production issue lines error", e); }
        finally { DB.close(rs, ps); }
        return sb.append("]").toString();
    }

    /**
     * Builds issue lines for one PP_Order (Manufacturing window).
     * Aggregates all type-110 Cost Collector rows for this order by product and locator.
     */
    private String buildCCIssueLines(int ppOrderId) {
        StringBuilder sb = new StringBuilder("[");
        String sql =
            "SELECT p.value AS prod_value, SUM(pcc.movementqty) AS qty, " +
            "       w.value AS wh_value " +
            "FROM adempiere.pp_cost_collector pcc " +
            "JOIN adempiere.m_product p        ON p.m_product_id   = pcc.m_product_id " +
            "LEFT JOIN adempiere.m_locator loc ON loc.m_locator_id = pcc.m_locator_id " +
            "LEFT JOIN adempiere.m_warehouse w ON w.m_warehouse_id = loc.m_warehouse_id " +
            "WHERE pcc.pp_order_id = ? AND pcc.costcollectortype = '110' " +
            "  AND pcc.docstatus = 'CO' " +
            "GROUP BY p.value, w.value ORDER BY p.value";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, ppOrderId); rs = ps.executeQuery(); boolean first = true;
            while (rs.next()) {
                if (!first) sb.append(","); first = false;
                sb.append("{");
                sb.append("\"ProductValue\":").append(jv(rs.getString("prod_value"))).append(",");
                sb.append("\"MovementQty\":").append(jn(rs.getBigDecimal("qty")));
                String wh = rs.getString("wh_value");
                if (wh != null) sb.append(",\"LocatorValue\":").append(jv(wh));
                sb.append("}");
            }
        } catch (Exception e) { log.log(Level.WARNING, "CC issue lines error", e); }
        finally { DB.close(rs, ps); }
        return sb.append("]").toString();
    }


    // ═════════════════════════════════════════════════════════════════════════
    // PART 5 – Contractual Production Receive  *** DISABLED – NOT USED IN KFG ***
    //
    // WHY DISABLED:
    //   This part would record finished-good receipts FROM an external subcontractor
    //   (Mushak 4.3 – "Goods Received from Contractor").  In KFG, all M_Production
    //   records have c_bpartner_id = NULL because production is entirely in-house.
    //   There is no external contractor to receive goods from, so this VAT endpoint
    //   is never applicable to KFG data.
    //   This method is kept as a reference implementation for future use only.
    //
    // HOW IT WOULD WORK (when enabled):
    //   SOURCE : KFG M_Transaction (movementtype = 'P+', isEndProduct = 'Y')
    //            joined to M_Production WHERE c_bpartner_id IS NOT NULL AND > 0.
    //     → Only productions that have an external BPartner are sent here
    //       (i.e., the finished goods came back from a subcontractor).
    //     → Internal productions (no BPartner) go to Part 7 – syncProduction().
    //
    //   NOTE   : PP_Cost_Collector type = '100' (Manufacturing Receipt) is also
    //            excluded because KFG's PP_Cost_Collector rows have issubcontracting
    //            = NULL / 'N' for every record – all manufacturing receipts are
    //            treated as internal and handled in Part 7.
    //
    //   FILTER  : movementdate >= PROD_SYNC_FROM  AND  created > lastRun
    //   VAT API : POST /api/v1/contractualproductionreceive/add   (Mushak 4.3)
    // ═════════════════════════════════════════════════════════════════════════

    private void syncContractualProductionReceive(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun  = loadLastRun(kfgClientId, CFG_CMP);
        Timestamp fromDate = Timestamp.valueOf(PROD_SYNC_FROM + " 00:00:00");
        addLog("Part 5 – Contractual Production Receive. From: " + PROD_SYNC_FROM + "  Last run: " + lastRun);
        int count = 0;

        /*
         * One VAT receive record per M_Production document.
         * The end-product line (isEndProduct='Y') in M_ProductionLine identifies
         * the finished good; its P+ M_Transaction gives us the actual received qty.
         * GROUP BY is needed because multiple P+ rows may exist for the same production.
         */
        String sql =
            "SELECT mp.m_production_id, mp.documentno, mp.movementdate, mp.description, " +
            "       mp.ad_org_id, p.value AS prod_value, " +
            "       ABS(SUM(mt.movementqty)) AS production_qty, " +
            "       w.value AS wh_value, bp.value AS bp_value " +
            "FROM adempiere.m_transaction mt " +
            "JOIN adempiere.m_productionline mpl ON mpl.m_productionline_id = mt.m_productionline_id " +
            "JOIN adempiere.m_production mp      ON mp.m_production_id      = mpl.m_production_id " +
            "JOIN adempiere.m_product p          ON p.m_product_id           = mt.m_product_id " +
            "LEFT JOIN adempiere.m_locator loc   ON loc.m_locator_id         = mt.m_locator_id " +
            "LEFT JOIN adempiere.m_warehouse w   ON w.m_warehouse_id         = loc.m_warehouse_id " +
            "LEFT JOIN adempiere.c_bpartner bp   ON bp.c_bpartner_id         = mp.c_bpartner_id " +
            "WHERE mt.ad_client_id = ? " +
            "  AND mt.movementtype = 'P+' " +
            "  AND mpl.isendproduct = 'Y' " +          // only the finished-good line
            "  AND mp.c_bpartner_id IS NOT NULL " +    // contractual (external) only
            "  AND mp.c_bpartner_id > 0 " +
            "  AND mt.movementdate >= ? " +
            "  AND mt.created > ? " +
            "GROUP BY mp.m_production_id, mp.documentno, mp.movementdate, mp.description, " +
            "         mp.ad_org_id, p.value, w.value, bp.value " +
            "ORDER BY mp.m_production_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId);
            ps.setTimestamp(2, fromDate);
            ps.setTimestamp(3, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP CMP " + docNo + " – no VAT org"); continue; }
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"ProductValue\":").append(jv(rs.getString("prod_value"))).append(",");
                    json.append("\"ProductionQty\":").append(jn(rs.getBigDecimal("production_qty"))).append(",");
                    json.append("\"MovementDate\":").append(jv(fmtDate(rs.getTimestamp("movementdate"))));
                    String bp = rs.getString("bp_value");
                    if (bp != null) json.append(",\"BPartnerValue\":").append(jv(bp));
                    String whVal = rs.getString("wh_value");
                    if (whVal != null) json.append(",\"LocatorValue\":").append(jv(whVal));
                    String desc = rs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append("}");
                    int rc = vatApiCall("POST", "/contractualproductionreceive/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("CMP error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("CMP error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog("Part 5 done – Production Receive: " + count);
    }


    // ═════════════════════════════════════════════════════════════════════════
    // PART 6 – Physical Inventory  *** DISABLED – NOT USED IN KFG ***
    //
    // WHY DISABLED:
    //   KFG does not conduct physical inventory counts through the iDempiere
    //   Physical Inventory window.  Stock reconciliation is handled by a separate
    //   internal process that has not yet been mapped to VAT Mushak reporting.
    //   Activating this part prematurely would push empty or unverified records
    //   to the VAT system and create incorrect Mushak entries.
    //   This method is retained as a complete reference implementation so it can
    //   be activated as soon as KFG's physical inventory process is connected to
    //   the VAT workflow.
    //
    // HOW IT WOULD WORK (when enabled):
    //   SOURCE  : KFG M_Inventory WHERE C_DocType.name ILIKE '%Physical Inventory%'
    //             and docstatus = 'CO' and created > lastRun.
    //   LINES   : M_InventoryLine.QtyCount (the physically counted quantity per
    //             product per locator) – one line per M_InventoryLine row.
    //   VAT API : POST /api/v1/physicalinventory/add
    // ═════════════════════════════════════════════════════════════════════════

    private void syncPhysicalInventory(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, CFG_PI);
        addLog("Part 6 – Physical Inventory. Last run: " + lastRun);
        int count = 0;
        String sql =
            "SELECT i.m_inventory_id, i.documentno, i.movementdate, i.description, " +
            "       i.ad_org_id, w.value AS wh_value " +
            "FROM adempiere.m_inventory i " +
            "JOIN adempiere.c_doctype dt   ON dt.c_doctype_id   = i.c_doctype_id " +
            "JOIN adempiere.m_warehouse w  ON w.m_warehouse_id  = i.m_warehouse_id " +
            "WHERE i.ad_client_id = ? AND i.docstatus = 'CO' " +
            "  AND dt.name ILIKE '%Physical Inventory%' " +
            "  AND i.created > ? ORDER BY i.m_inventory_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId); ps.setTimestamp(2, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP PI " + docNo + " – no VAT org"); continue; }
                    String whName = kfgOrgToName.get(orgId);
                    /* buildInventoryLines aggregates M_InventoryLine.QtyCount per product. */
                    String lines  = buildInventoryLines(rs.getInt("m_inventory_id"), "QtyCount");
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"MovementDate\":").append(jv(fmtDate(rs.getTimestamp("movementdate")))).append(",");
                    if (whName != null) json.append(",\"WarehouseValue\":").append(jv(whName));
                    String desc = rs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append(",\"Lines\":").append(lines);
                    json.append("}");
                    int rc = vatApiCall("POST", "/physicalinventory/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("PI error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("PI error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog("Part 6 done – PI: " + count);
    }


    // ═════════════════════════════════════════════════════════════════════════
    // PART 7 – Production  (internal, no BPartner)
    //
    // PURPOSE : Sync internal finished-good production records to VAT Mushak 4.4.
    //
    // SOURCE 1 – Production Window (M_Transaction P+ without BPartner)
    //   KFG M_Transaction (movementtype='P+', isEndProduct='Y') linked via
    //   m_productionline to M_Production WHERE c_bpartner_id IS NULL.
    //   → Productions WITH a BPartner go to Part 5 (contractual receive).
    //
    // SOURCE 2 – Manufacturing Window / Cost Collector (PP_Cost_Collector type=100)
    //   PP_Cost_Collector.costcollectortype='100' = Material Receipt (finished good).
    //   All KFG manufacturing receipts are treated as internal because the
    //   issubcontracting flag is not used in this KFG instance (always NULL).
    //   One VAT production record per Cost Collector receipt entry.
    //
    // FILTER  : movementdate >= PROD_SYNC_FROM AND created > lastRun
    // VAT API : POST /api/v1/production/add
    // ═════════════════════════════════════════════════════════════════════════

    private void syncProduction(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun  = loadLastRun(kfgClientId, CFG_MMP);
        Timestamp fromDate = Timestamp.valueOf(PROD_SYNC_FROM + " 00:00:00");
        addLog("Part 7 – Production. From: " + PROD_SYNC_FROM + "  Last run: " + lastRun);
        int count = 0;

        /* ── Source 1: M_Production window (P+ end product, no BPartner) ──────
         * Same structure as Part 5 but filtered to productions with NO BPartner.
         */
        String sql =
            "SELECT mp.m_production_id, mp.documentno, mp.movementdate, " +
            "       mp.description, mp.name, mp.ad_org_id, " +
            "       p.value AS prod_value, " +
            "       ABS(SUM(mt.movementqty)) AS production_qty, " +
            "       w.value AS wh_value " +
            "FROM adempiere.m_transaction mt " +
            "JOIN adempiere.m_productionline mpl ON mpl.m_productionline_id = mt.m_productionline_id " +
            "JOIN adempiere.m_production mp      ON mp.m_production_id      = mpl.m_production_id " +
            "JOIN adempiere.m_product p          ON p.m_product_id           = mt.m_product_id " +
            "LEFT JOIN adempiere.m_locator loc   ON loc.m_locator_id         = mt.m_locator_id " +
            "LEFT JOIN adempiere.m_warehouse w   ON w.m_warehouse_id         = loc.m_warehouse_id " +
            "WHERE mt.ad_client_id = ? " +
            "  AND mt.movementtype = 'P+' AND mpl.isendproduct = 'Y' " +
            "  AND (mp.c_bpartner_id IS NULL OR mp.c_bpartner_id <= 0) " + // internal only
            "  AND mt.movementdate >= ? AND GREATEST(mt.created, mt.updated) > ? " +
            "GROUP BY mp.m_production_id, mp.documentno, mp.movementdate, " +
            "         mp.description, mp.name, mp.ad_org_id, p.value, w.value " +
            "ORDER BY mp.m_production_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId);
            ps.setTimestamp(2, fromDate);
            ps.setTimestamp(3, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP MMP " + docNo + " – no VAT org"); continue; }
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"ProductValue\":").append(jv(rs.getString("prod_value"))).append(",");
                    json.append("\"ProductionQty\":").append(jn(rs.getBigDecimal("production_qty"))).append(",");
                    json.append("\"MovementDate\":").append(jv(fmtDate(rs.getTimestamp("movementdate"))));
                    String whVal = rs.getString("wh_value");
                    if (whVal != null) json.append(",\"LocatorValue\":").append(jv(whVal));
                    String name = rs.getString("name");
                    if (name != null) json.append(",\"Name\":").append(jv(name));
                    String desc = rs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append("}");
                    int rc = vatApiCall("POST", "/production/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("MMP error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("MMP error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }

        /* ── Source 2: Cost Collector Material Receipt (type=100) ──────────────
         * Each type-100 PP_Cost_Collector row = one finished good receipt from
         * the Manufacturing window.  One VAT production record per row.
         */
        String ccSql =
            "SELECT pcc.pp_cost_collector_id, pcc.documentno, pcc.movementdate, " +
            "       pcc.ad_org_id, pcc.movementqty AS production_qty, pcc.description, " +
            "       p.value AS prod_value, w.value AS wh_value " +
            "FROM adempiere.pp_cost_collector pcc " +
            "JOIN adempiere.m_product p        ON p.m_product_id   = pcc.m_product_id " +
            "LEFT JOIN adempiere.m_locator loc ON loc.m_locator_id = pcc.m_locator_id " +
            "LEFT JOIN adempiere.m_warehouse w ON w.m_warehouse_id = loc.m_warehouse_id " +
            "WHERE pcc.ad_client_id = ? AND pcc.costcollectortype = '100' " +
            "  AND pcc.docstatus = 'CO' " +
            "  AND pcc.movementdate >= ? AND GREATEST(pcc.created, pcc.updated) > ? " +
            "ORDER BY pcc.pp_cost_collector_id";
        PreparedStatement ccPs = null; ResultSet ccRs = null;
        try {
            ccPs = DB.prepareStatement(ccSql, get_TrxName());
            ccPs.setInt(1, kfgClientId);
            ccPs.setTimestamp(2, fromDate);
            ccPs.setTimestamp(3, lastRun);
            ccRs = ccPs.executeQuery();
            while (ccRs.next()) {
                String docNo = ccRs.getString("documentno");
                int    orgId = ccRs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP CC-Prod " + docNo + " – no VAT org"); continue; }
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"ProductValue\":").append(jv(ccRs.getString("prod_value"))).append(",");
                    json.append("\"ProductionQty\":").append(jn(ccRs.getBigDecimal("production_qty"))).append(",");
                    json.append("\"MovementDate\":").append(jv(fmtDate(ccRs.getTimestamp("movementdate"))));
                    String whVal = ccRs.getString("wh_value");
                    if (whVal != null) json.append(",\"LocatorValue\":").append(jv(whVal));
                    String desc = ccRs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append("}");
                    int rc = vatApiCall("POST", "/production/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("CC-Prod error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("CC-Prod error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(ccRs, ccPs); }

        addLog("Part 7 done – Production: " + count);
    }


    // ═════════════════════════════════════════════════════════════════════════
    // PARTS 8, 9, 10 – Disposal of Inventory  (Mushak 4.4, 4.5, 4.6)
    //
    // KFG SOURCE : M_Transaction (movementtype = 'I-', Internal Use Out)
    //              linked via M_InventoryLine → M_Inventory (docstatus='CO').
    //              One VAT record per M_Inventory document; lines are M_Transaction
    //              rows aggregated by product + locator.
    //
    // SPLIT BY PRODUCT CATEGORY (raw material vs. non-raw material):
    //
    //   Part 8 – Disposal of Unused Input  (Mushak 4.4)
    //     Raw materials only:
    //       M_Product_Category.name ILIKE 'Feed RM%'          (Feed mill raw ingredients)
    //       OR M_Product_Category.name ILIKE '%Raw Material%'  (all other raw inputs)
    //     Represents raw materials that were consumed / wasted without being
    //     processed into a finished product.
    //
    //   Part 9 – Disposal of Damaged Goods  (Mushak 4.5)
    //     All NON-raw-material lines: finished goods, packaging, spares, etc.
    //     NOT (pc.name ILIKE 'Feed RM%' OR pc.name ILIKE '%Raw Material%')
    //     Represents goods written off due to damage, expiry, or other loss.
    //
    //   Part 10 – Waste / By-product Disposal  (Mushak 4.6)  *** DISABLED ***
    //     Products in the "Wastage Material" category: pc.name ILIKE '%Wastage%'
    //     No transactions posted in KFG yet – see method comment.
    //
    // FILTER  : i.docstatus = 'CO'  AND  mt.created > lastRun
    // VAT API : POST /api/v1/{disposalunusedinput | disposaldamagedgoods | wastebyproductdisposal}/add
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Part 8 – Disposal of Unused Input (Mushak 4.4) → /api/v1/disposalunusedinput
     *
     * Picks M_Transaction I- rows whose product belongs to a raw-material category
     * (name ILIKE 'Feed RM%' or '%Raw Material%'), groups them by M_Inventory document,
     * and sends one VAT record per document.
     * Lines are aggregated by product + locator using M_Transaction.movementqty.
     */
    private void syncDisposalUnusedInput(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, CFG_IU44);
        addLog("Part 8 – Disposal Unused Input. Last run: " + lastRun);
        int count = 0;

        /* DISTINCT on m_inventory_id: multiple I- transactions can belong to the same
         * inventory document; we need one VAT record per document, not per transaction. */
        String sql =
            "SELECT DISTINCT i.m_inventory_id, i.documentno, i.movementdate, " +
            "       i.description, i.ad_org_id, w.value AS wh_value " +
            "FROM adempiere.m_transaction mt " +
            "JOIN adempiere.m_inventoryline il    ON il.m_inventoryline_id    = mt.m_inventoryline_id " +
            "JOIN adempiere.m_inventory i          ON i.m_inventory_id         = il.m_inventory_id " +
            "JOIN adempiere.m_product p            ON p.m_product_id           = mt.m_product_id " +
            "JOIN adempiere.m_product_category pc  ON pc.m_product_category_id = p.m_product_category_id " +
            "JOIN adempiere.m_warehouse w          ON w.m_warehouse_id         = i.m_warehouse_id " +
            "WHERE mt.ad_client_id = ? " +
            "  AND mt.movementtype = 'I-' " +
            "  AND i.docstatus = 'CO' " +
            "  AND (pc.name ILIKE 'Feed RM%' OR pc.name ILIKE '%Raw Material%') " +
            "  AND GREATEST(mt.created, mt.updated) > ? " +
            "ORDER BY i.m_inventory_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId);
            ps.setTimestamp(2, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP IU44 " + docNo + " – no VAT org"); continue; }
                    String whName = kfgOrgToName.get(orgId);
                    String lines  = buildDisposalLines(rs.getInt("m_inventory_id"), true);
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"MovementDate\":").append(jv(fmtDate(rs.getTimestamp("movementdate"))));
                    if (whName != null) json.append(",\"WarehouseValue\":").append(jv(whName));
                    String desc = rs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append(",\"Lines\":").append(lines);
                    json.append("}");
                    int rc = vatApiCall("POST", "/disposalunusedinput/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("IU44 error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("IU44 error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog("Part 8 done – Disposal Unused Input: " + count);
    }

    /**
     * Part 9 – Disposal of Damaged Goods (Mushak 4.5) → /api/v1/disposaldamagedgoods
     *
     * Picks M_Transaction I- rows whose product does NOT belong to a raw-material
     * category (i.e., category name does NOT match 'Feed RM%' or '%Raw Material%'),
     * groups them by M_Inventory document, and sends one VAT record per document.
     * Covers finished goods, packaging, spares, and any other non-raw product
     * written off due to damage, expiry, or loss.
     * Lines are aggregated by product + locator using M_Transaction.movementqty.
     */
    private void syncDisposalDamagedGoods(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, CFG_IU45);
        addLog("Part 9 – Disposal Damaged Goods. Last run: " + lastRun);
        int count = 0;

        String sql =
            "SELECT DISTINCT i.m_inventory_id, i.documentno, i.movementdate, " +
            "       i.description, i.ad_org_id, w.value AS wh_value " +
            "FROM adempiere.m_transaction mt " +
            "JOIN adempiere.m_inventoryline il    ON il.m_inventoryline_id    = mt.m_inventoryline_id " +
            "JOIN adempiere.m_inventory i          ON i.m_inventory_id         = il.m_inventory_id " +
            "JOIN adempiere.m_product p            ON p.m_product_id           = mt.m_product_id " +
            "JOIN adempiere.m_product_category pc  ON pc.m_product_category_id = p.m_product_category_id " +
            "JOIN adempiere.m_warehouse w          ON w.m_warehouse_id         = i.m_warehouse_id " +
            "WHERE mt.ad_client_id = ? " +
            "  AND mt.movementtype = 'I-' " +
            "  AND i.docstatus = 'CO' " +
            "  AND NOT (pc.name ILIKE 'Feed RM%' OR pc.name ILIKE '%Raw Material%') " +
            "  AND GREATEST(mt.created, mt.updated) > ? " +
            "ORDER BY i.m_inventory_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId);
            ps.setTimestamp(2, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP IU45 " + docNo + " – no VAT org"); continue; }
                    String whName = kfgOrgToName.get(orgId);
                    String lines  = buildDisposalLines(rs.getInt("m_inventory_id"), false);
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"MovementDate\":").append(jv(fmtDate(rs.getTimestamp("movementdate"))));
                    if (whName != null) json.append(",\"WarehouseValue\":").append(jv(whName));
                    String desc = rs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append(",\"Lines\":").append(lines);
                    json.append("}");
                    int rc = vatApiCall("POST", "/disposaldamagedgoods/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("IU45 error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("IU45 error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog("Part 9 done – Disposal Damaged Goods: " + count);
    }

    /**
     * Convenience overload for Parts 8 and 9.
     * rawMaterialOnly=true  → (pc.name ILIKE 'Feed RM%' OR pc.name ILIKE '%Raw Material%')
     * rawMaterialOnly=false → NOT (pc.name ILIKE 'Feed RM%' OR pc.name ILIKE '%Raw Material%')
     */
    private String buildDisposalLines(int inventoryId, boolean rawMaterialOnly) {
        String catFilter = rawMaterialOnly
            ? "(pc.name ILIKE 'Feed RM%' OR pc.name ILIKE '%Raw Material%')"
            : "NOT (pc.name ILIKE 'Feed RM%' OR pc.name ILIKE '%Raw Material%')";
        return buildDisposalLines(inventoryId, catFilter);
    }

    /**
     * Builds disposal lines JSON for one M_Inventory document using M_Transaction rows.
     *
     * Uses movementtype='I-' (Internal Use Out) from M_Transaction for accurate posted
     * quantities.  ABS() is applied because I- quantities are stored as negative.
     * catFilter is a raw SQL WHERE fragment applied to M_Product_Category alias "pc"
     * (e.g. "pc.name ILIKE '%Wastage%'") so callers can split lines by product category.
     *
     * @param inventoryId KFG M_Inventory.m_inventory_id
     * @param catFilter   SQL fragment on column pc.name (no leading AND)
     */
    private String buildDisposalLines(int inventoryId, String catFilter) {
        StringBuilder sb = new StringBuilder("[");
        String sql =
            "SELECT p.value AS prod_value, ABS(SUM(mt.movementqty)) AS qty, " +
            "       w.value AS wh_value " +
            "FROM adempiere.m_transaction mt " +
            "JOIN adempiere.m_inventoryline il    ON il.m_inventoryline_id    = mt.m_inventoryline_id " +
            "JOIN adempiere.m_product p            ON p.m_product_id           = mt.m_product_id " +
            "JOIN adempiere.m_product_category pc  ON pc.m_product_category_id = p.m_product_category_id " +
            "LEFT JOIN adempiere.m_locator loc     ON loc.m_locator_id         = mt.m_locator_id " +
            "LEFT JOIN adempiere.m_warehouse w     ON w.m_warehouse_id         = loc.m_warehouse_id " +
            "WHERE il.m_inventory_id = ? AND mt.movementtype = 'I-' " +
            "  AND " + catFilter +
            " GROUP BY p.value, w.value ORDER BY p.value";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, inventoryId); rs = ps.executeQuery(); boolean first = true;
            while (rs.next()) {
                if (!first) sb.append(","); first = false;
                sb.append("{");
                sb.append("\"ProductValue\":").append(jv(rs.getString("prod_value"))).append(",");
                sb.append("\"MovementQty\":").append(jn(rs.getBigDecimal("qty")));
                String wh = rs.getString("wh_value");
                if (wh != null) sb.append(",\"LocatorValue\":").append(jv(wh));
                sb.append("}");
            }
        } catch (Exception e) { log.log(Level.WARNING, "Disposal lines error inventoryId=" + inventoryId, e); }
        finally { DB.close(rs, ps); }
        return sb.append("]").toString();
    }


    /**
     * Part 10 – Waste / By-product Disposal (Mushak 4.6) → /api/v1/wastebyproductdisposal
     *
     * *** DISABLED – NOT USED IN KFG ***
     * The "Wastage Material" product category exists in KFG (9 products) but no
     * Internal Use Inventory transactions have been posted against it.  There is
     * therefore no data to send to the VAT system.  Retained here as a complete
     * reference implementation; re-enable in doIt() when KFG begins posting waste
     * write-offs through the Internal Use Inventory window for Wastage Material products.
     */
    private void syncWasteByProductDisposal(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, CFG_IU46);
        addLog("Part 10 – Waste By-product Disposal. Last run: " + lastRun);
        int count = 0;

        String sql =
            "SELECT DISTINCT i.m_inventory_id, i.documentno, i.movementdate, " +
            "       i.description, i.ad_org_id, w.value AS wh_value " +
            "FROM adempiere.m_transaction mt " +
            "JOIN adempiere.m_inventoryline il    ON il.m_inventoryline_id    = mt.m_inventoryline_id " +
            "JOIN adempiere.m_inventory i          ON i.m_inventory_id         = il.m_inventory_id " +
            "JOIN adempiere.m_product p            ON p.m_product_id           = mt.m_product_id " +
            "JOIN adempiere.m_product_category pc  ON pc.m_product_category_id = p.m_product_category_id " +
            "JOIN adempiere.m_warehouse w          ON w.m_warehouse_id         = i.m_warehouse_id " +
            "WHERE mt.ad_client_id = ? " +
            "  AND mt.movementtype = 'I-' " +
            "  AND i.docstatus = 'CO' " +
            "  AND pc.name ILIKE '%Wastage%' " +
            "  AND mt.created > ? " +
            "ORDER BY i.m_inventory_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId);
            ps.setTimestamp(2, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP IU46 " + docNo + " – no VAT org"); continue; }
                    String whName = kfgOrgToName.get(orgId);
                    String lines  = buildDisposalLines(rs.getInt("m_inventory_id"), "pc.name ILIKE '%Wastage%'");
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"MovementDate\":").append(jv(fmtDate(rs.getTimestamp("movementdate"))));
                    if (whName != null) json.append(",\"WarehouseValue\":").append(jv(whName));
                    String desc = rs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append(",\"Lines\":").append(lines);
                    json.append("}");
                    int rc = vatApiCall("POST", "/wastebyproductdisposal/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("IU46 error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("IU46 error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog("Part 10 done – Waste By-product Disposal: " + count);
    }

    /**
     * Generic disposal implementation used only by Part 10 (Waste / By-product).
     * Parts 8 and 9 have their own dedicated implementations (syncDisposalUnusedInput
     * and syncDisposalDamagedGoods) that filter by product category via M_Transaction.
     *
     * Queries M_Inventory by C_DocType name pattern and sends each document to
     * the given VAT REST endpoint.  Lines use M_InventoryLine.QtyInternalUse.
     */
    private void syncDisposalInventory(int kfgClientId, String cfgKey,
                                        String endpoint, String doctypeName, String label) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, cfgKey);
        addLog(label + ". Last run: " + lastRun);
        int count = 0;
        String sql =
            "SELECT i.m_inventory_id, i.documentno, i.movementdate, i.description, " +
            "       i.ad_org_id, w.value AS wh_value " +
            "FROM adempiere.m_inventory i " +
            "JOIN adempiere.c_doctype dt  ON dt.c_doctype_id  = i.c_doctype_id " +
            "JOIN adempiere.m_warehouse w ON w.m_warehouse_id = i.m_warehouse_id " +
            "WHERE i.ad_client_id = ? AND i.docstatus = 'CO' " +
            "  AND dt.name ILIKE ? AND i.created > ? ORDER BY i.m_inventory_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId);
            ps.setString(2, "%" + doctypeName + "%");
            ps.setTimestamp(3, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP " + endpoint + " " + docNo); continue; }
                    String whName = kfgOrgToName.get(orgId);
                    String lines  = buildInventoryLines(rs.getInt("m_inventory_id"), "QtyInternalUse");
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"MovementDate\":").append(jv(fmtDate(rs.getTimestamp("movementdate"))));
                    if (whName != null) json.append(",\"WarehouseValue\":").append(jv(whName));
                    String desc = rs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append(",\"Lines\":").append(lines);
                    json.append("}");
                    int rc = vatApiCall("POST", "/" + endpoint + "/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog(endpoint + " error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog(endpoint + " error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog(label + " done – count: " + count);
    }

    /**
     * Builds inventory lines JSON for one M_Inventory document.
     * qtyField is either "QtyCount" (physical inventory) or "QtyInternalUse" (disposal).
     * LocatorValue = KFG M_Warehouse.Value (mapped to VAT M_Locator.Value in Part 1).
     */
    private String buildInventoryLines(int inventoryId, String qtyField) {
        StringBuilder sb = new StringBuilder("[");
        String sql =
            "SELECT p.value AS prod_value, il.qtycount, il.qtyinternaluse, " +
            "       w.value AS wh_value " +
            "FROM adempiere.m_inventoryline il " +
            "JOIN adempiere.m_product p        ON p.m_product_id   = il.m_product_id " +
            "LEFT JOIN adempiere.m_locator loc ON loc.m_locator_id = il.m_locator_id " +
            "LEFT JOIN adempiere.m_warehouse w ON w.m_warehouse_id = loc.m_warehouse_id " +
            "WHERE il.m_inventory_id = ? ORDER BY il.line";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, inventoryId); rs = ps.executeQuery(); boolean first = true;
            while (rs.next()) {
                if (!first) sb.append(","); first = false;
                BigDecimal qty = "QtyInternalUse".equals(qtyField)
                        ? rs.getBigDecimal("qtyinternaluse")
                        : rs.getBigDecimal("qtycount");
                sb.append("{");
                sb.append("\"ProductValue\":").append(jv(rs.getString("prod_value"))).append(",");
                sb.append("\"").append(qtyField).append("\":").append(jn(qty));
                String wh = rs.getString("wh_value");
                if (wh != null) sb.append(",\"LocatorValue\":").append(jv(wh));
                sb.append("}");
            }
        } catch (Exception e) { log.log(Level.WARNING, "Inventory lines error", e); }
        finally { DB.close(rs, ps); }
        return sb.append("]").toString();
    }


    // ═════════════════════════════════════════════════════════════════════════
    // ═════════════════════════════════════════════════════════════════════════
    // PART 11 – Payment to Supplier
    //
    // SOURCE  : KFG C_Payment where docbasetype='APP', isreceipt='N', docstatus='CO'
    //           Lines resolved via C_AllocationHdr/C_AllocationLine → C_Invoice
    //
    // HEADER FIELDS:
    //   VATAmountSystem – SUM(t_bill_checking.sdeductedvatamount) for this payment.
    //                     Auto-calculated by the Bill Checking form (WBillChecking.getVatAmt()).
    //                     Formula per allocated invoice:
    //                       SUM(C_InvoiceTax.vatAmt) WHERE processed='Y' AND C_Tax_ID > 0
    //                       TDS = (invoiceVatAmt / C_Invoice.GrandTotal) × paymentAmount
    //                       Capped: if TDS > invoiceVatAmt then TDS = invoiceVatAmt
    //                     Stored as a positive value (negated before storage by the form).
    //                     Summed across all Bill Checking rows for this payment.
    //   VATAmountManual – SUM(t_bill_checking.deductedvatamnt) for this payment.
    //                     Entered manually by the bill checker in the "Deducted VAT Amount
    //                     (Manual)" field.  Editable only when VAT Deduction = "Yes" (1)
    //                     or "Partial/AV" (3); locked when "Not Applicable" (2).
    //                     t_bill_checking.totalvatamt = sdeductedvatamount + deductedvatamnt.
    //
    // LINE FIELDS (per allocated invoice):
    //   InvoiceNo  – C_Invoice.documentno
    //   Amount     – C_AllocationLine.amount (allocated payment amount)
    //   VDSAmount  – SUM(t_billtaxdeduction.amount) linked via t_bill_checking
    //                where t_bill_checking.c_invoice_id = the allocated invoice.
    //                VDS = VAT Deductible at Source (Section-52 / Section-89 etc.)
    //
    // FILTER  : cp.created > lastRun
    // VAT API : POST /api/v1/paymenttosupplier/add
    // ═════════════════════════════════════════════════════════════════════════

    private void syncPaymentToSupplier(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, CFG_APP);
        addLog("Part 11 – Payment to Supplier. Last run: " + lastRun);
        int count = 0;

        /*
         * VAT subqueries return NULL (not 0) when no Bill Checking record exists for
         * this payment.  NULL is used intentionally so the JSON builder can omit the
         * field entirely rather than sending VATAmountSystem:0 for payments that were
         * never processed through the Bill Checking form.
         * A single payment can have multiple t_bill_checking rows (one per bill),
         * so SUM() aggregates all completed rows for this payment.
         */
        String sql =
            "SELECT cp.c_payment_id, cp.documentno, cp.datetrx, cp.dateacct, " +
            "       cp.ad_org_id, cp.tendertype, cp.payamt, cp.description, " +
            "       bp.value AS bp_value, " +
            "       (SELECT SUM(bc.sdeductedvatamount) FROM adempiere.t_bill_checking bc " +
            "         WHERE bc.c_payment_id = cp.c_payment_id " +
            "           AND bc.docstatus = 'CO') AS vat_system, " +
            "       (SELECT SUM(bc.deductedvatamnt) FROM adempiere.t_bill_checking bc " +
            "         WHERE bc.c_payment_id = cp.c_payment_id " +
            "           AND bc.docstatus = 'CO') AS vat_manual " +
            "FROM adempiere.c_payment cp " +
            "JOIN adempiere.c_doctype dt       ON dt.c_doctype_id   = cp.c_doctype_id " +
            "LEFT JOIN adempiere.c_bpartner bp ON bp.c_bpartner_id  = cp.c_bpartner_id " +
            "WHERE cp.ad_client_id = ? AND cp.docstatus = 'CO' AND cp.isreceipt = 'N' " +
            "  AND dt.docbasetype = 'APP' " +
            "  AND (GREATEST(cp.created, cp.updated) > ? " +
            "       OR EXISTS (SELECT 1 FROM adempiere.t_bill_checking bc " +
            "                  WHERE bc.c_payment_id = cp.c_payment_id " +
            "                    AND bc.docstatus = 'CO' AND bc.updated > ?)) " +
            "ORDER BY cp.c_payment_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId);
            ps.setTimestamp(2, lastRun);  // GREATEST(cp.created, cp.updated) > ?
            ps.setTimestamp(3, lastRun);  // bc.updated > ? (bill checking EXISTS check)
            rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP APP " + docNo); continue; }
                    int paymentId = rs.getInt("c_payment_id");
                    String lines = buildPaymentLines(paymentId);
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    String bp = rs.getString("bp_value");
                    if (bp != null) json.append("\"BPartnerValue\":").append(jv(bp)).append(",");
                    json.append("\"TenderType\":").append(jv(rs.getString("tendertype"))).append(",");
                    json.append("\"DateTrx\":").append(jv(fmtDate(rs.getTimestamp("datetrx")))).append(",");
                    json.append("\"DateAcct\":").append(jv(fmtDate(rs.getTimestamp("dateacct"))));
                    /* VAT fields: omit entirely when no Bill Checking record exists for
                     * this payment (subquery returns NULL).  Only send when a non-zero
                     * value is present so the VAT system does not receive misleading zeros. */
                    BigDecimal vatSystem = rs.getBigDecimal("vat_system");
                    if (vatSystem != null && vatSystem.compareTo(BigDecimal.ZERO) != 0)
                        json.append(",\"VATAmountSystem\":").append(jn(vatSystem));
                    BigDecimal vatManual = rs.getBigDecimal("vat_manual");
                    if (vatManual != null && vatManual.compareTo(BigDecimal.ZERO) != 0)
                        json.append(",\"VATAmountManual\":").append(jn(vatManual));
                    String desc = rs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append(",\"Lines\":").append(lines);
                    json.append("}");
                    int rc = vatApiCall("POST", "/paymenttosupplier/add", json.toString());
                    if (rc < 300) {
                        syncCount++; count++;
                        postVDSApprovalsForPayment(paymentId);
                        postVDSPaymentsForPayment(paymentId);
                    } else { errorCount++; addLog("APP error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("APP error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog("Part 11 done – Payments: " + count);
    }

    /**
     * Builds payment lines for one C_Payment.
     * Each line = one invoice allocated against this payment via C_AllocationLine.
     * Fields: InvoiceNo, Amount.
     * VDSAmount is NOT sent — it is auto-calculated by the VAT software.
     */
    private String buildPaymentLines(int paymentId) {
        StringBuilder sb = new StringBuilder("[");
        String sql =
            "SELECT inv.documentno AS inv_no, al.amount " +
            "FROM adempiere.c_allocationhdr ah " +
            "JOIN adempiere.c_allocationline al ON al.c_allocationhdr_id = ah.c_allocationhdr_id " +
            "JOIN adempiere.c_invoice inv       ON inv.c_invoice_id      = al.c_invoice_id " +
            "WHERE al.c_payment_id = ? AND ah.isactive = 'Y'";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, paymentId); rs = ps.executeQuery(); boolean first = true;
            while (rs.next()) {
                if (!first) sb.append(","); first = false;
                sb.append("{");
                sb.append("\"InvoiceNo\":").append(jv(rs.getString("inv_no"))).append(",");
                sb.append("\"Amount\":").append(jn(rs.getBigDecimal("amount")));
                sb.append("}");
            }
        } catch (Exception e) { log.log(Level.WARNING, "Payment lines error paymentId=" + paymentId, e); }
        finally { DB.close(rs, ps); }
        return sb.append("]").toString();
    }

    /**
     * For each invoice allocated to this payment that carries VDS tax,
     * posts one VDS Approval record to the VAT system.
     * Called immediately after a successful /paymenttosupplier/add POST (Part 11).
     */
    private void postVDSApprovalsForPayment(int paymentId) {
        String sql =
            "SELECT i.c_invoice_id, i.documentno, i.dateacct, i.ad_org_id " +
            "FROM adempiere.c_allocationhdr ah " +
            "JOIN adempiere.c_allocationline al ON al.c_allocationhdr_id = ah.c_allocationhdr_id " +
            "JOIN adempiere.c_invoice i         ON i.c_invoice_id        = al.c_invoice_id " +
            "WHERE al.c_payment_id = ? AND ah.isactive = 'Y' " +
            "  AND EXISTS (" +
            "       SELECT 1 FROM adempiere.c_invoicetax it " +
            "       JOIN adempiere.c_tax tx ON tx.c_tax_id = it.c_tax_id " +
            "       WHERE it.c_invoice_id = i.c_invoice_id AND tx.name ILIKE '%VDS%')";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, paymentId); rs = ps.executeQuery();
            while (rs.next()) {
                String invNo  = rs.getString("documentno");
                int    orgId  = rs.getInt("ad_org_id");
                String orgVal = kfgOrgToVATOrgValue.get(orgId);
                if (orgVal == null) { addLog("SKIP VDSA (no VAT org) for invoice " + invNo); continue; }
                try {
                    String lines = buildVDSLines(rs.getInt("c_invoice_id"), invNo);
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgVal)).append(",");
                    json.append("\"DateAcct\":").append(jv(fmtDate(rs.getTimestamp("dateacct"))));
                    json.append(",\"Lines\":").append(lines);
                    json.append("}");
                    int rc = vatApiCall("POST", "/vdsapproval/add", json.toString());
                    if (rc < 300) syncCount++;
                    else { errorCount++; addLog("VDSA error HTTP " + rc + " for invoice " + invNo); }
                } catch (Exception e) { errorCount++; addLog("VDSA error invoice " + invNo + ": " + e.getMessage()); }
            }
        } catch (Exception e) { log.log(Level.WARNING, "postVDSApprovalsForPayment error paymentId=" + paymentId, e); }
        finally { DB.close(rs, ps); }
    }

    /**
     * For each VDS challan whose lines contain an invoice allocated to this payment,
     * posts one VDS Payment record to the VAT system.
     * Called immediately after postVDSApprovalsForPayment (Part 11 success chain).
     * Link: c_payment → c_allocationline.c_invoice_id → t_challanline.c_invoice_id → t_challan.
     */
    private void postVDSPaymentsForPayment(int paymentId) {
        String sql =
            "SELECT DISTINCT ch.t_challan_id, ch.documentno, ch.datefrom, ch.grandtotal, " +
            "       ch.description, ch.ad_org_id, ch.challanno, ch.vatcode " +
            "FROM adempiere.t_challan ch " +
            "JOIN adempiere.t_challanline cl ON cl.t_challan_id = ch.t_challan_id " +
            "WHERE ch.docstatus = 'CO' AND ch.challantype ILIKE '%VDS%' " +
            "  AND cl.c_invoice_id IN (" +
            "       SELECT al.c_invoice_id " +
            "       FROM adempiere.c_allocationhdr ah " +
            "       JOIN adempiere.c_allocationline al ON al.c_allocationhdr_id = ah.c_allocationhdr_id " +
            "       WHERE al.c_payment_id = ? AND ah.isactive = 'Y' " +
            "         AND al.c_invoice_id IS NOT NULL) " +
            "ORDER BY ch.t_challan_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, paymentId); rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                String orgVal = kfgOrgToVATOrgValue.get(orgId);
                if (orgVal == null) { addLog("SKIP VDSP (no VAT org) for challan " + docNo); continue; }
                try {
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgVal)).append(",");
                    json.append("\"DateTrx\":").append(jv(fmtDate(rs.getTimestamp("datefrom")))).append(",");
                    json.append("\"PayAmt\":").append(jn(rs.getBigDecimal("grandtotal")));
                    String challanNo = rs.getString("challanno");
                    if (challanNo != null) json.append(",\"TrackingNo\":").append(jv(challanNo));
                    String vatCode = rs.getString("vatcode");
                    if (vatCode != null) json.append(",\"ReferenceNo\":").append(jv(vatCode));
                    String desc = rs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append("}");
                    int rc = vatApiCall("POST", "/vdspayment/add", json.toString());
                    if (rc < 300) syncCount++;
                    else { errorCount++; addLog("VDSP error HTTP " + rc + " for challan " + docNo); }
                } catch (Exception e) { errorCount++; addLog("VDSP error challan " + docNo + ": " + e.getMessage()); }
            }
        } catch (Exception e) { log.log(Level.WARNING, "postVDSPaymentsForPayment error paymentId=" + paymentId, e); }
        finally { DB.close(rs, ps); }
    }


    // ═════════════════════════════════════════════════════════════════════════
    // PART 12 – VDS Approval  (purchase-side VDS deducted from supplier invoices)
    //
    // SOURCE  : KFG C_Invoice (docbasetype IN 'APC','API') where at least one
    //           C_InvoiceTax row links to a C_Tax whose name contains 'VDS'.
    //           Each invoice generates one VDS Approval record in VAT.
    // FILTER  : docstatus='CO' AND created > lastRun
    // VAT API : POST /api/v1/vdsapproval/add
    // ═════════════════════════════════════════════════════════════════════════

    private void syncVDSApproval(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, CFG_VDSA);
        addLog("Part 12 – VDS Approval. Last run: " + lastRun);
        int count = 0;
        String sql =
            "SELECT i.c_invoice_id, i.documentno, i.dateinvoiced, i.ad_org_id, i.dateacct " +
            "FROM adempiere.c_invoice i " +
            "JOIN adempiere.c_doctype dt ON dt.c_doctype_id = i.c_doctype_id " +
            "WHERE i.ad_client_id = ? AND i.docstatus = 'CO' " +
            "  AND dt.docbasetype IN ('APC','API') AND GREATEST(i.created, i.updated) > ? " +
            "  AND EXISTS (" +
            "       SELECT 1 FROM adempiere.c_invoicetax it " +
            "       JOIN adempiere.c_tax tx ON tx.c_tax_id = it.c_tax_id " +
            "       WHERE it.c_invoice_id = i.c_invoice_id AND tx.name ILIKE '%VDS%') " +
            "ORDER BY i.c_invoice_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId); ps.setTimestamp(2, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP VDSA " + docNo); continue; }
                    /* Lines = VDS tax amounts per invoice tax row. */
                    String lines = buildVDSLines(rs.getInt("c_invoice_id"), docNo);
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"DateAcct\":").append(jv(fmtDate(rs.getTimestamp("dateacct"))));
                    json.append(",\"Lines\":").append(lines);
                    json.append("}");
                    int rc = vatApiCall("POST", "/vdsapproval/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("VDSA error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("VDSA error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog("Part 12 done – VDS Approval: " + count);
    }

    /**
     * Builds VDS lines for one invoice.
     * Each line represents a VDS-tagged tax amount on that invoice.
     * Falls back to a zero-amount line if no VDS tax rows exist.
     */
    private String buildVDSLines(int invoiceId, String invoiceNo) {
        StringBuilder sb = new StringBuilder("[");
        String sql =
            "SELECT it.taxamt FROM adempiere.c_invoicetax it " +
            "JOIN adempiere.c_tax tx ON tx.c_tax_id = it.c_tax_id " +
            "WHERE it.c_invoice_id = ? AND tx.name ILIKE '%VDS%'";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, invoiceId); rs = ps.executeQuery(); boolean first = true;
            while (rs.next()) {
                if (!first) sb.append(","); first = false;
                sb.append("{\"InvoiceNo\":").append(jv(invoiceNo));
                sb.append(",\"VDSAmt\":").append(jn(rs.getBigDecimal("taxamt")));
                sb.append("}");
            }
        } catch (Exception e) { log.log(Level.WARNING, "VDS lines error", e); }
        finally { DB.close(rs, ps); }
        /* Ensure at least one line exists so the VAT API does not reject the payload. */
        if (sb.length() == 1)
            sb.append("{\"InvoiceNo\":").append(jv(invoiceNo)).append(",\"VDSAmt\":0}");
        return sb.append("]").toString();
    }


    // ═════════════════════════════════════════════════════════════════════════
    // PART 13 – VDS Payment  (payment of collected VDS to treasury)
    //
    // SOURCE  : KFG T_Challan where challantype LIKE '%VDS%' and docstatus='CO'
    // FILTER  : created > lastRun
    // VAT API : POST /api/v1/vdspayment/add
    // ═════════════════════════════════════════════════════════════════════════

    private void syncVDSPayment(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, CFG_VDSP);
        addLog("Part 13 – VDS Payment. Last run: " + lastRun);
        int count = 0;
        String sql =
            "SELECT ch.t_challan_id, ch.documentno, ch.datefrom, ch.grandtotal, " +
            "       ch.description, ch.ad_org_id, ch.challanno, ch.vatcode " +
            "FROM adempiere.t_challan ch " +
            "WHERE ch.ad_client_id = ? AND ch.docstatus = 'CO' " +
            "  AND ch.challantype ILIKE '%VDS%' AND GREATEST(ch.created, ch.updated) > ? " +
            "ORDER BY ch.t_challan_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId); ps.setTimestamp(2, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP VDSP " + docNo); continue; }
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"DateTrx\":").append(jv(fmtDate(rs.getTimestamp("datefrom")))).append(",");
                    json.append("\"PayAmt\":").append(jn(rs.getBigDecimal("grandtotal")));
                    String challanNo = rs.getString("challanno");
                    if (challanNo != null) json.append(",\"TrackingNo\":").append(jv(challanNo));
                    String vatCode = rs.getString("vatcode");
                    if (vatCode != null) json.append(",\"ReferenceNo\":").append(jv(vatCode));
                    String desc = rs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append("}");
                    int rc = vatApiCall("POST", "/vdspayment/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("VDSP error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("VDSP error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog("Part 13 done – VDS Payment: " + count);
    }


    // ═════════════════════════════════════════════════════════════════════════
    // PART 14 – VDS On Sales  (VDS deducted by customer on sales invoices)
    //
    // SOURCE  : KFG C_Invoice (docbasetype IN 'ARC','ARI') where at least one
    //           C_InvoiceTax row links to a C_Tax whose name contains 'VDS'.
    // FILTER  : docstatus='CO' AND created > lastRun
    // VAT API : POST /api/v1/vdsonsales/add
    // ═════════════════════════════════════════════════════════════════════════

    private void syncVDSOnSales(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, CFG_VDSS);
        addLog("Part 14 – VDS On Sales. Last run: " + lastRun);
        int count = 0;
        String sql =
            "SELECT i.c_invoice_id, i.documentno, i.dateinvoiced, i.ad_org_id, i.dateacct " +
            "FROM adempiere.c_invoice i " +
            "JOIN adempiere.c_doctype dt ON dt.c_doctype_id = i.c_doctype_id " +
            "WHERE i.ad_client_id = ? AND i.docstatus = 'CO' " +
            "  AND dt.docbasetype IN ('ARC','ARI') AND GREATEST(i.created, i.updated) > ? " +
            "  AND EXISTS (" +
            "       SELECT 1 FROM adempiere.c_invoicetax it " +
            "       JOIN adempiere.c_tax tx ON tx.c_tax_id = it.c_tax_id " +
            "       WHERE it.c_invoice_id = i.c_invoice_id AND tx.name ILIKE '%VDS%') " +
            "ORDER BY i.c_invoice_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId); ps.setTimestamp(2, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP VDSS " + docNo); continue; }
                    String lines = buildVDSLines(rs.getInt("c_invoice_id"), docNo);
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"DateAcct\":").append(jv(fmtDate(rs.getTimestamp("dateacct"))));
                    json.append(",\"Lines\":").append(lines);
                    json.append("}");
                    int rc = vatApiCall("POST", "/vdsonsales/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("VDSS error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("VDSS error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog("Part 14 done – VDS On Sales: " + count);
    }


    // ═════════════════════════════════════════════════════════════════════════
    // PART 15 – Treasury Deposit  (VAT collected deposited to government treasury)
    //
    // SOURCE  : KFG C_BankStatement (docbasetype='CMB', processed='Y')
    //           Represents bank transfers made to the government treasury account.
    // FILTER  : created > lastRun
    // VAT API : POST /api/v1/treasurydeposit/add
    //           TenderType defaults to 'T' (treasury transfer).
    // ═════════════════════════════════════════════════════════════════════════

    private void syncTreasuryDeposit(int kfgClientId, Timestamp runStart) throws Exception {
        Timestamp lastRun = loadLastRun(kfgClientId, CFG_TDT);
        addLog("Part 15 – Treasury Deposit. Last run: " + lastRun);
        int count = 0;
        String sql =
            "SELECT bs.c_bankstatement_id, bs.name AS documentno, bs.statementdate, " +
            "       bs.ad_org_id, bs.endingbalance, bs.description " +
            "FROM adempiere.c_bankstatement bs " +
            "JOIN adempiere.c_doctype dt ON dt.c_doctype_id = bs.c_doctype_id " +
            "WHERE bs.ad_client_id = ? AND bs.processed = 'Y' " +
            "  AND dt.docbasetype = 'CMB' AND GREATEST(bs.created, bs.updated) > ? " +
            "ORDER BY bs.c_bankstatement_id";
        PreparedStatement ps = null; ResultSet rs = null;
        try {
            ps = DB.prepareStatement(sql, get_TrxName());
            ps.setInt(1, kfgClientId); ps.setTimestamp(2, lastRun);
            rs = ps.executeQuery();
            while (rs.next()) {
                String docNo = rs.getString("documentno");
                int    orgId = rs.getInt("ad_org_id");
                try {
                    String orgValue = kfgOrgToVATOrgValue.get(orgId);
                    if (orgValue == null) { addLog("SKIP TDT " + docNo); continue; }
                    StringBuilder json = new StringBuilder("{");
                    json.append("\"OrgValue\":").append(jv(orgValue)).append(",");
                    json.append("\"DateTrx\":").append(jv(fmtDate(rs.getTimestamp("statementdate")))).append(",");
                    json.append("\"PayAmt\":").append(jn(rs.getBigDecimal("endingbalance")));
                    json.append(",\"TenderType\":\"T\"");    // T = treasury transfer
                    String desc = rs.getString("description");
                    if (desc != null) json.append(",\"Description\":").append(jv(desc));
                    json.append("}");
                    int rc = vatApiCall("POST", "/treasurydeposit/add", json.toString());
                    if (rc < 300) { syncCount++; count++; }
                    else { errorCount++; addLog("TDT error HTTP " + rc + " for " + docNo); }
                } catch (Exception e) { errorCount++; addLog("TDT error " + docNo + ": " + e.getMessage()); }
            }
        } finally { DB.close(rs, ps); }
        addLog("Part 15 done – Treasury Deposit: " + count);
    }


    // ═════════════════════════════════════════════════════════════════════════
    // REST API HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Authenticates with the VAT REST API and returns the Bearer token.
     * Calls POST /api/v1/auth/tokens with ClientName, UserName, Password.
     * The token is valid for the duration of the process run.
     * Throws if the response does not contain a "token" field.
     */
    private String getVATToken() throws Exception {
        String body = "{\"UserName\":\"" + VAT_API_USER + "\","
                    + "\"Password\":\"" + VAT_API_PASS + "\","
                    + "\"ClientName\":\"" + VAT_API_CLIENT + "\","
                    + "\"Language\":\"en_US\"}";
        String resp = vatHttpCall("POST", VAT_API_BASE + "/auth/tokens", body, null);
        int idx = resp.indexOf("\"token\"");
        if (idx < 0)
            throw new Exception("No token in auth response: "
                    + resp.substring(0, Math.min(200, resp.length())));
        /* Parse token value: extract string between first quote pair after "token": */
        int start = resp.indexOf("\"", idx + 8) + 1;
        int end   = resp.indexOf("\"", start);
        return resp.substring(start, end);
    }

    /**
     * Sends one REST call to the VAT API and returns the HTTP status code.
     * Attaches the Bearer token obtained from getVATToken().
     * On HTTP 4xx/5xx, logs the error body (up to 300 chars) to addLog().
     *
     * @param method  "POST" or "PATCH"
     * @param path    path relative to VAT_API_BASE, e.g. "/businesspartner/add"
     * @param body    JSON payload string
     */
    private int vatApiCall(String method, String path, String body) throws Exception {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(VAT_API_BASE + path).openConnection();
            conn.setRequestMethod(method);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + vatToken);
            conn.setConnectTimeout(30_000);
            conn.setReadTimeout(60_000);
            if (body != null) {
                byte[] bytes = body.getBytes("UTF-8");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Length", String.valueOf(bytes.length));
                try (OutputStream os = conn.getOutputStream()) { os.write(bytes); }
            }
            int code = conn.getResponseCode();
            if (code >= 400) {
                InputStream es = conn.getErrorStream();
                if (es != null) {
                    String err = new String(es.readAllBytes(), "UTF-8");
                    addLog("  " + method + " " + path + " → HTTP " + code
                            + ": " + err.substring(0, Math.min(300, err.length())));
                }
            }
            return code;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /**
     * Low-level HTTP call that returns the full response body as a String.
     * Used only for the auth token request (which needs the body, not just the status).
     *
     * @param token  if null, no Authorization header is added
     */
    private String vatHttpCall(String method, String url, String body, String token)
            throws Exception {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod(method);
            conn.setRequestProperty("Content-Type", "application/json");
            if (token != null) conn.setRequestProperty("Authorization", "Bearer " + token);
            conn.setConnectTimeout(15_000);
            conn.setReadTimeout(30_000);
            if (body != null) {
                byte[] bytes = body.getBytes("UTF-8");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Length", String.valueOf(bytes.length));
                try (OutputStream os = conn.getOutputStream()) { os.write(bytes); }
            }
            int code = conn.getResponseCode();
            InputStream is = (code < 400) ? conn.getInputStream() : conn.getErrorStream();
            return is != null ? new String(is.readAllBytes(), "UTF-8") : "";
        } finally {
            if (conn != null) conn.disconnect();
        }
    }


    // ═════════════════════════════════════════════════════════════════════════
    // JSON / DATE HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Wraps a string as a JSON value with double-quote escaping.
     * Returns "null" (unquoted) if the value is null.
     * Example:  jv("Acme's")  →  "\"Acme\\'s\""
     */
    private String jv(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\")
                        .replace("\"", "\\\"")
                        .replace("\n", "\\n")
                        .replace("\r", "\\r") + "\"";
    }

    /**
     * Converts a BigDecimal to a plain JSON number string.
     * Returns "0" if the value is null.
     */
    private String jn(BigDecimal d) {
        return d != null ? d.toPlainString() : "0";
    }

    /**
     * Formats a Timestamp as "yyyy-MM-dd" wrapped in JSON double-quotes.
     * Falls back to today's date if the timestamp is null.
     */
    private String fmtDate(Timestamp ts) {
        if (ts == null) return "\"" + new SimpleDateFormat(DT_FMT).format(new Date()) + "\"";
        return "\"" + new SimpleDateFormat(DT_FMT).format(new Date(ts.getTime())) + "\"";
    }

    /**
     * URL-encodes a string for use in REST path segments (e.g. BP code with spaces).
     * Replaces '+' with '%20' to produce proper path encoding.
     */
    private String urlEncode(String s) {
        if (s == null) return "";
        try { return java.net.URLEncoder.encode(s, "UTF-8").replace("+", "%20"); }
        catch (Exception e) { return s; }
    }


    // ═════════════════════════════════════════════════════════════════════════
    // AD_SYSCONFIG TIMESTAMP HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Loads the last successful run timestamp for the given entity key.
     * Returns the epoch (1970-01-01) if no entry exists, triggering a full sync.
     */
    private Timestamp loadLastRun(int kfgClientId, String cfgKey) {
        String val = DB.getSQLValueString(get_TrxName(),
            "SELECT configvalue FROM adempiere.ad_sysconfig WHERE name=? AND ad_client_id=?",
            cfgKey, kfgClientId);
        if (val == null || val.isBlank()) val = EPOCH;
        try {
            return new Timestamp(new SimpleDateFormat(TS_FMT).parse(val.trim()).getTime());
        } catch (Exception e) {
            return new Timestamp(0L);
        }
    }

    /**
     * Saves the run-start timestamp as the new lastRun value for the given entity key.
     * Uses run-start (not run-end) to avoid a gap between the query window and
     * the moment the record is written.
     * Performs an UPDATE if the row exists, otherwise INSERT.
     */
    private void saveLastRun(int kfgClientId, String cfgKey, Timestamp runStart) {
        String tsStr = new SimpleDateFormat(TS_FMT).format(new Date(runStart.getTime()));
        int existing = DB.getSQLValue(get_TrxName(),
            "SELECT COUNT(*) FROM adempiere.ad_sysconfig WHERE name=? AND ad_client_id=?",
            cfgKey, kfgClientId);
        if (existing > 0) {
            DB.executeUpdate(
                "UPDATE adempiere.ad_sysconfig " +
                "SET configvalue=?, updated=now() WHERE name=? AND ad_client_id=?",
                new Object[]{tsStr, cfgKey, kfgClientId}, false, get_TrxName());
        } else {
            DB.executeUpdate(
                "INSERT INTO adempiere.ad_sysconfig " +
                "(ad_sysconfig_id, ad_sysconfig_uu, ad_client_id, ad_org_id, " +
                " name, configvalue, entitytype, isactive, created, createdby, updated, updatedby) " +
                "VALUES (nextval('adempiere.ad_sysconfig_seq'),?,?,0,?,?,'U','Y',now(),100,now(),100)",
                new Object[]{UUID.randomUUID().toString(), kfgClientId, cfgKey, tsStr},
                false, get_TrxName());
        }
    }


    // ═════════════════════════════════════════════════════════════════════════
    // VAT JDBC HELPERS  (Part 1 only)
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Retrieves the next available primary key from the VAT AD_Sequence table
     * for the given table name, and increments the sequence counter.
     * Must be called inside an active transaction; the UPDATE is committed with
     * the surrounding data rows via commitVAT().
     */
    private int getNextVATId(String tableName) throws SQLException {
        int nextId;
        try (PreparedStatement ps = vatConn.prepareStatement(
                "SELECT currentnext FROM adempiere.ad_sequence " +
                "WHERE name=? AND isactive='Y' FOR UPDATE")) {
            ps.setString(1, tableName);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("AD_Sequence not found: " + tableName);
                nextId = rs.getInt(1);
            }
        }
        try (PreparedStatement ps = vatConn.prepareStatement(
                "UPDATE adempiere.ad_sequence " +
                "SET currentnext=currentnext+incrementno WHERE name=? AND isactive='Y'")) {
            ps.setString(1, tableName);
            ps.executeUpdate();
        }
        return nextId;
    }

    /** Opens a new JDBC connection to the VAT PostgreSQL database. */
    private Connection openVATConnection() throws Exception {
        Class.forName("org.postgresql.Driver");
        return DriverManager.getConnection(VAT_DB_URL, VAT_DB_USER, VAT_DB_PASS);
    }

    /** Commits the current VAT JDBC transaction. Logs but swallows errors. */
    private void commitVAT() {
        try { vatConn.commit(); }
        catch (Exception e) { log.log(Level.WARNING, "VAT commit failed", e); }
    }

    /** Rolls back the current VAT JDBC transaction. Logs but swallows errors. */
    private void rollbackVAT() {
        try { if (vatConn != null) vatConn.rollback(); }
        catch (Exception e) { log.log(Level.WARNING, "VAT rollback failed", e); }
    }

    /** Closes the VAT JDBC connection silently. */
    private void closeVATConnection() {
        try { if (vatConn != null) { vatConn.close(); vatConn = null; } }
        catch (Exception ignored) {}
    }
}
