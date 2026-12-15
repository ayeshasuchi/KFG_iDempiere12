package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/*
	@12jul2026@
	Schedule-table-driven feed quantity lookup, sourced from T_CBFFeedSchedule / T_CBFFeedScheduleLine
	instead of the hardcoded per-stage constants in CBFCalculateFeedQty.java. Each line holds an exact
	gram/bird qty for a single bird-age Day against a specific M_Product_ID, so a stage total or a
	cumulative-to-date total (e.g. Finisher, requested incrementally) are both just a SUM(Qty) over the
	scheduled days up to and including the requested day.

	The active schedule is the one with IsActive='Y' and the latest ValidFrom <= now.

	CBFCalculateFeedQty.java is left as-is for callers not yet migrated to this class.
*/
public class CBFFeedScheduleQty {

	/** Logger */
	protected transient CLogger log = CLogger.getCLogger(CBFFeedScheduleQty.class);

	private static final BigDecimal FEED_IN_BAG = new BigDecimal(50); //50 kg per Bag

	/**
	 * Cumulative feed qty (Kg, rounded to 50kg bags) for a product from the active feed schedule,
	 * summed over every scheduled day up to and including <code>day</code>.
	 */
	public BigDecimal getFeedQty(String trxName, BigDecimal birdQty, int m_Product_ID, int day, int scheduleID) {
		return calcFeedQty(birdQty, getScheduledGramPerBird(trxName, m_Product_ID, day, scheduleID));
	}

	/**
	 * Full stage total (Kg, rounded to 50kg bags): sums every scheduled day for m_Product_ID,
	 * regardless of bird age. Use this for a feed that is requested once as a flat stage total
	 * (e.g. the batch-opening feed), as opposed to a feed requested incrementally as birds age.
	 */
	public BigDecimal getFeedQty(String trxName, BigDecimal birdQty, int m_Product_ID, int scheduleID) {
		return calcFeedQty(birdQty, getScheduledGramPerBird(trxName, m_Product_ID, null,scheduleID));
	}

	private BigDecimal calcFeedQty(BigDecimal birdQty, BigDecimal gramPerBird) {

		BigDecimal feedQty = birdQty.multiply(gramPerBird);
		feedQty = feedQty.divide(new BigDecimal(1000), 10, BigDecimal.ROUND_HALF_UP); //KG
		feedQty = (feedQty.divide(FEED_IN_BAG, 10, BigDecimal.ROUND_HALF_UP)).setScale(0, BigDecimal.ROUND_HALF_UP); //50 kg per Bag
		feedQty = feedQty.multiply(FEED_IN_BAG).setScale(0, BigDecimal.ROUND_HALF_UP);

		if (feedQty == null)
			feedQty = Env.ZERO;
		return feedQty;
	}

	/**
	 * Sum of gram/bird qty scheduled for m_Product_ID from the active schedule. If
	 * <code>day</code> is null, sums every scheduled day for the product (full stage total);
	 * otherwise sums every line with Day <= day (cumulative-to-date).
	 */
	public BigDecimal getScheduledGramPerBird(String trxName, int m_Product_ID, Integer day, int scheduleID) {

		BigDecimal gram = Env.ZERO;

		//int scheduleID = getActiveScheduleID(trxName);
		if (scheduleID <= 0) {
			scheduleID = getActiveScheduleID(trxName);
		}
			//return gram;

		String sql = "SELECT COALESCE(SUM(Qty),0) FROM T_CBFFeedScheduleLine "
				+ "WHERE T_CBFFeedSchedule_ID=? AND M_Product_ID=? AND IsActive='Y'"
				+ (day != null ? " AND Day<=?" : "");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, scheduleID);
			pstmt.setInt(2, m_Product_ID);
			if (day != null)
				pstmt.setInt(3, day);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				gram = rs.getBigDecimal(1);
			}
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql, ex);
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		if (gram == null)
			gram = Env.ZERO;
		return gram;
	}

	/**
	 * One resolved batch-opening feed line: a product and its qty (Kg, bag-rounded).
	 */
	public static class BatchOpeningFeedLine {
		public final int productID;
		public final int cutoffDay;
		public final BigDecimal qty;
		public BatchOpeningFeedLine(int productID, int cutoffDay, BigDecimal qty) {
			this.productID = productID;
			this.cutoffDay = cutoffDay;
			this.qty = qty;
		}
	}

	/**
	 * {M_Product_ID, cutoff Day} for every distinct product flagged BatchOpeningFeed='Y' in
	 * <code>scheduleID</code>, where the cutoff Day is that product's own last (max Day) flagged
	 * line. Empty if the schedule has no batch-opening feed configured, or scheduleID <= 0.
	 */
	public List<int[]> getBatchOpeningFeedProductDays(String trxName, int scheduleID) {

		List<int[]> productDays = new ArrayList<int[]>();

		if (scheduleID <= 0) {
			scheduleID = getActiveScheduleID(trxName);
		}
		//return productDays;

		String sql = "SELECT M_Product_ID, MAX(Day) FROM T_CBFFeedScheduleLine "
				+ "WHERE T_CBFFeedSchedule_ID=? AND BatchOpeningFeed='Y' AND IsActive='Y' "
				+ "GROUP BY M_Product_ID";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, scheduleID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				productDays.add(new int[] {rs.getInt(1), rs.getInt(2)});
			}
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql, ex);
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return productDays;
	}

	/** Same as {@link #getBatchOpeningFeedProductDays(String, int)}, using the active schedule. */
	public List<int[]> getBatchOpeningFeedProductDays(String trxName) {
		return getBatchOpeningFeedProductDays(trxName, getActiveScheduleID(trxName));
	}

	/**
	 * Batch-opening feed lines (Kg, bag-rounded), one per distinct product flagged
	 * BatchOpeningFeed='Y' in <code>scheduleID</code> (see
	 * {@link #getBatchOpeningFeedProductDays(String, int)}), each summed over every scheduled day
	 * up to and including that product's own cutoff Day (e.g. days 1-10 of Pre-Starter, even if
	 * only day 10's line is actually flagged). A schedule can flag more than one product this way
	 * (e.g. Pre-Starter fully, plus part of Starter), so every batch created from it gets one
	 * requisition line per product.
	 */
	public List<BatchOpeningFeedLine> getBatchOpeningFeedLines(String trxName, BigDecimal birdQty, int scheduleID) {

		List<BatchOpeningFeedLine> lines = new ArrayList<BatchOpeningFeedLine>();
		for (int[] productDay : getBatchOpeningFeedProductDays(trxName, scheduleID)) {
			int productID = productDay[0];
			int cutoffDay = productDay[1];
			BigDecimal qty = getFeedQty(trxName, birdQty, productID, cutoffDay,scheduleID);
			lines.add(new BatchOpeningFeedLine(productID, cutoffDay, qty));
		}
		return lines;
	}

	/** Same as {@link #getBatchOpeningFeedLines(String, BigDecimal, int)}, using the active schedule. */
	public List<BatchOpeningFeedLine> getBatchOpeningFeedLines(String trxName, BigDecimal birdQty) {
		return getBatchOpeningFeedLines(trxName, birdQty, getActiveScheduleID(trxName));
	}

	/**
	 * Combined batch-opening feed qty (Kg, bag-rounded) across every product flagged
	 * BatchOpeningFeed='Y' in <code>scheduleID</code>. See
	 * {@link #getBatchOpeningFeedLines(String, BigDecimal, int)}.
	 */
	public BigDecimal getBatchOpeningFeedQty(String trxName, BigDecimal birdQty, int scheduleID) {

		BigDecimal total = Env.ZERO;
		for (BatchOpeningFeedLine line : getBatchOpeningFeedLines(trxName, birdQty, scheduleID)) {
			total = total.add(line.qty);
		}
		return total;
	}

	/** Same as {@link #getBatchOpeningFeedQty(String, BigDecimal, int)}, using the active schedule. */
	public BigDecimal getBatchOpeningFeedQty(String trxName, BigDecimal birdQty) {
		return getBatchOpeningFeedQty(trxName, birdQty, getActiveScheduleID(trxName));
	}

	/**
	 * Every distinct M_Product_ID in <code>scheduleID</code> whose Name matches
	 * <code>namePattern</code> (case-insensitive SQL LIKE, e.g. "%grower%"), optionally excluding
	 * names matching <code>excludePattern</code> (e.g. "%pre-starter%" when looking for "Starter").
	 * No product code is hardcoded anywhere here — the product(s) for a feed phase are resolved
	 * purely from whatever is actually scheduled and named that way. If <code>scheduleID</code> is
	 * <= 0, falls back to the active schedule (e.g. an older batch with no schedule of its own).
	 */
	public List<Integer> getProductIDsByName(String trxName, String namePattern, String excludePattern, int scheduleID) {

		List<Integer> productIDs = new ArrayList<Integer>();

		//scheduleID = resolveScheduleID(trxName, scheduleID);
		if (scheduleID <= 0) {
			scheduleID = resolveScheduleID(trxName, scheduleID);
		}
		//return productIDs;

		String sql = "SELECT DISTINCT l.M_Product_ID FROM T_CBFFeedScheduleLine l "
				+ "JOIN M_Product p ON p.M_Product_ID = l.M_Product_ID "
				+ "WHERE l.T_CBFFeedSchedule_ID=? AND l.IsActive='Y' AND lower(p.Name) LIKE ?"
				+ (excludePattern != null ? " AND lower(p.Name) NOT LIKE ?" : "");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, scheduleID);
			pstmt.setString(2, namePattern.toLowerCase());
			if (excludePattern != null)
				pstmt.setString(3, excludePattern.toLowerCase());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				productIDs.add(rs.getInt(1));
			}
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql, ex);
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return productIDs;
	}

	/** Same as {@link #getProductIDsByName(String, String, String, int)}, using the active schedule. */
	public List<Integer> getProductIDsByName(String trxName, String namePattern, String excludePattern) {
		return getProductIDsByName(trxName, namePattern, excludePattern, 0);
	}

	/**
	 * Feed lines (Kg, bag-rounded), one per distinct product whose Name matches
	 * <code>namePattern</code> in <code>scheduleID</code> (see
	 * {@link #getProductIDsByName(String, String, String, int)}). If <code>day</code> is null,
	 * each line is that product's full stage total; otherwise it's that product's cumulative total
	 * up to and including <code>day</code> (e.g. Finisher, requested up to the rearing period).
	 */
	public List<BatchOpeningFeedLine> getFeedLinesByName(String trxName, BigDecimal birdQty, String namePattern,
			String excludePattern, Integer day, int scheduleID) {

		List<BatchOpeningFeedLine> lines = new ArrayList<BatchOpeningFeedLine>();
		for (int productID : getProductIDsByName(trxName, namePattern, excludePattern, scheduleID)) {
			BigDecimal qty = day != null
					? getFeedQty(trxName, birdQty, productID, day,scheduleID)
					: getFeedQty(trxName, birdQty, productID,scheduleID);
			lines.add(new BatchOpeningFeedLine(productID, day != null ? day : 0, qty));
		}
		return lines;
	}

	/** Same as {@link #getFeedLinesByName(String, BigDecimal, String, String, Integer, int)}, using the active schedule. */
	public List<BatchOpeningFeedLine> getFeedLinesByName(String trxName, BigDecimal birdQty, String namePattern,
			String excludePattern, Integer day) {
		return getFeedLinesByName(trxName, birdQty, namePattern, excludePattern, day, 0);
	}

	/** Combined qty (Kg, bag-rounded) across every product matched by {@link #getFeedLinesByName(String, BigDecimal, String, String, Integer, int)}. */
	public BigDecimal getFeedQtyByName(String trxName, BigDecimal birdQty, String namePattern, String excludePattern,
			Integer day, int scheduleID) {

		BigDecimal total = Env.ZERO;
		for (BatchOpeningFeedLine line : getFeedLinesByName(trxName, birdQty, namePattern, excludePattern, day, scheduleID)) {
			total = total.add(line.qty);
		}
		return total;
	}

	/** Same as {@link #getFeedQtyByName(String, BigDecimal, String, String, Integer, int)}, using the active schedule. */
	public BigDecimal getFeedQtyByName(String trxName, BigDecimal birdQty, String namePattern, String excludePattern, Integer day) {
		return getFeedQtyByName(trxName, birdQty, namePattern, excludePattern, day, 0);
	}

	/** requestedScheduleID if > 0, otherwise the active schedule. */
	private int resolveScheduleID(String trxName, int requestedScheduleID) {
		return requestedScheduleID > 0 ? requestedScheduleID : getActiveScheduleID(trxName);
	}

	/**
	 * All active feed schedules (IsActive='Y'), latest ValidFrom first, as KeyNamePair
	 * (T_CBFFeedSchedule_ID, "Name vVersion (ValidFrom)") for a picklist. So a batch-opening feed
	 * can be resolved "version wise" instead of always the latest.
	 */
	public List<KeyNamePair> getSchedules(String trxName) {

		List<KeyNamePair> schedules = new ArrayList<KeyNamePair>();

		String sql = "SELECT T_CBFFeedSchedule_ID, Name, Version, ValidFrom FROM T_CBFFeedSchedule "
				+ "WHERE IsActive='Y' ORDER BY ValidFrom DESC";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				int id = rs.getInt(1);
				String name = rs.getString(2);
				String version = rs.getString(3);
				java.sql.Timestamp validFrom = rs.getTimestamp(4);
				String display = name + (version != null ? " v" + version : "")
						+ (validFrom != null ? " (" + validFrom.toString().substring(0, 10) + ")" : "");
				schedules.add(new KeyNamePair(id, display));
			}
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql, ex);
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return schedules;
	}

	/**
	 * Resolve M_Product_ID from the product's Value (ERP code), e.g. "1035". 0 if not found.
	 */
	public int getProductID(String trxName, String value) {

		int productID = 0;

		String sql = "SELECT M_Product_ID FROM M_Product WHERE IsActive='Y' AND Value=?";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setString(1, value);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				productID = rs.getInt(1);
			}
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql, ex);
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return productID;
	}

	/**
	 * Active T_CBFFeedSchedule_ID: IsActive='Y', latest ValidFrom <= now. 0 if none found.
	 */
	private int getActiveScheduleID(String trxName) {

		int id = 0;

		String sql = "SELECT T_CBFFeedSchedule_ID FROM T_CBFFeedSchedule "
				+ "WHERE IsActive='Y' AND ValidFrom <= now() "
				+ "ORDER BY ValidFrom DESC fetch first row only";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				id = rs.getInt(1);
			}
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql, ex);
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return id;
	}

}
