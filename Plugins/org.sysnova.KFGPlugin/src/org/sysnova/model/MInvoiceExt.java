package org.sysnova.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MActivity;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MConversionRate;
import org.compiere.model.MCurrency;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MInvoiceTax;
import org.compiere.model.MTax;
import org.compiere.model.MUOM;
import org.compiere.process.DocAction;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MInvoiceExt extends MInvoice {

	public MInvoiceExt(Properties ctx, int C_Invoice_ID, String trxName) {
		super(ctx, C_Invoice_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInvoiceExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	public boolean calculateTaxTotal() {
		// ##################### Start: T20 ##################
		// Added by Shusmita for ait calculation
		System.out.println(getC_DocType().getName());
		/**
		 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
		 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
		 */
		// AITCalculation at=new AITCalculation(getCtx(), getC_Invoice_ID(),
		// get_TrxName());
		// BigDecimal aimt=at.calculateTotalAIT(isReversal(),getC_DocType().getName());

		CalculateTDSVDS at = new CalculateTDSVDS(getCtx(), getC_Invoice_ID(), get_TrxName());
		at.TDSVDS(isReversal(), getC_DocType().getName());
		// Rifat END
		// shusmita isReversal()
		// ##################### End: T20 ####################

		super.calculateTaxTotal();

		// ##################### Start: T20 ##################
		// existing ademipiere code with sysnova modified.
		// Lines
		BigDecimal totalLines = Env.ZERO;
		ArrayList<Integer> taxList = new ArrayList<Integer>();
		// MInvoiceLine[] lines = getLines(false); Rifat Block for get Ait calculated
		// new InvoiceLine
		MInvoiceLine[] lines = getLines(true);// added this Rifat 01 Apr 2017
		for (int i = 0; i < lines.length; i++) {
			// MInvoiceLine line = lines[i];// Rifat block For for VAT & AIT Excluded.
			MInvoiceLine line = new MInvoiceLine(getCtx(), lines[i].get_ID(), get_TrxName()); // Rifat Added For for VAT
																								// & AIT Excluded.
			if (!taxList.contains(line.getC_Tax_ID())) {
				MInvoiceTax iTax = MInvoiceTax.get(line, getPrecision(), false, get_TrxName()); // current Tax
				if (iTax != null) {
					iTax.setIsTaxIncluded(isTaxIncluded());
					if (!iTax.calculateTaxFromLines())
						return false;
					iTax.saveEx();
					taxList.add(line.getC_Tax_ID());
				}
			}
			totalLines = totalLines.add(line.getLineNetAmt());
		}

		// Taxes
		BigDecimal grandTotal = totalLines;
		MInvoiceTax[] taxes = getTaxes(true);
		for (int i = 0; i < taxes.length; i++) {
			MInvoiceTax iTax = taxes[i];
			MTax tax = iTax.getTax();
			if (tax.isSummary()) {
				MTax[] cTaxes = tax.getChildTaxes(false); // Multiple taxes
				for (int j = 0; j < cTaxes.length; j++) {
					MTax cTax = cTaxes[j];
					BigDecimal taxAmt = cTax.calculateTax(iTax.getTaxBaseAmt(), isTaxIncluded(), getPrecision());
					//
					MInvoiceTax newITax = new MInvoiceTax(getCtx(), 0, get_TrxName());
					newITax.setClientOrg(this);
					newITax.setC_Invoice_ID(getC_Invoice_ID());
					newITax.setC_Tax_ID(cTax.getC_Tax_ID());
					newITax.setPrecision(getPrecision());
					newITax.setIsTaxIncluded(isTaxIncluded());
					newITax.setTaxBaseAmt(iTax.getTaxBaseAmt());
					newITax.setTaxAmt(taxAmt);
					newITax.saveEx(get_TrxName());
					//
					if (!isTaxIncluded())
						grandTotal = grandTotal.add(taxAmt);
				}
				iTax.deleteEx(true, get_TrxName());
			} else {
				// if (!isTaxIncluded())//Rifat blocked for VAT & AIT Excluded.
				if (!isTaxIncluded() && isSOTrx())// Rifat Added for VAT & AIT Excluded.
					grandTotal = grandTotal.add(iTax.getTaxAmt());
			}
		}
		/**
		 * Shusmita Added AIT Rifat Edit For for VAT & AIT Excluded. Date : 01 Sep 2016
		 */

		/**
		 * Rifat block this portion for not update grandtotal in Invoice Mail:
		 * Collection or deduction of withholding tax and VAT Date : 02 Dec 2020
		 *
		 * MInvoiceTax[] taxes1 = getTaxes(true); for (int i = 0; i < taxes1.length &&
		 * !isSOTrx(); i++) { MInvoiceTax iTax = taxes1[i]; MTax tax = iTax.getTax();
		 * if(getC_DocTypeTarget().getName().compareTo("AP CreditMemo")!=0 &&
		 * ((tax.getName().compareTo("AIT")==0) || tax.getName().compareTo("VAT & AIT
		 * Excluded")==0)) { grandTotal = grandTotal.add(iTax.getTaxAmt()); grandTotal =
		 * grandTotal.add(iTax.getVatAmt()); } } RIFAT BLOCKED END
		 */
		// Shusmita & Rifat End Added for VAT & AIT Excluded.Date : 01 Sep 2016
		/**
		 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
		 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
		 */
		boolean isiTaxFound = false;
		MInvoiceTax[] taxes1 = getTaxes(true);
		for (int i = 0; i < taxes1.length && !isSOTrx(); i++) {
			MInvoiceTax iTax = taxes1[i];
			MTax tax = iTax.getTax();
			{
				// grandTotal = grandTotal.add(iTax.getTaxAmt());
				// grandTotal = grandTotal.add(iTax.getVatAmt());// rifat change VDS deduction
				// during payment. Date 11 Jan 2023
				isiTaxFound = true;
			}
		}
		if (!isiTaxFound && !isSOTrx()) {
			throw new AdempiereException(Msg.getMsg(getCtx(), "MInvoiceTax Not Found. Please try again"));
		}
		// rifat end
		setTotalLines(totalLines);
		setGrandTotal(grandTotal);
		// ##################### End: T20 ####################

		return true;

	}

	@Override
	public String completeIt() {
		super.completeIt();

		/**
		 * Rifat added 31 Oct 2022 Check sales and purchase invoice value same for inter
		 * compay trx
		 */
		if (!isSOTrx()) {
			int Ref_Invoice_ID = getRef_Invoice_ID();
			if (Ref_Invoice_ID > 1) {
				MInvoice to = new MInvoice(getCtx(), Ref_Invoice_ID, get_TrxName());
				BigDecimal GrandTotal = this.getGrandTotal().subtract(to.getGrandTotal());
				BigDecimal TotalLines = this.getTotalLines().subtract(to.getTotalLines());
				if (GrandTotal.abs().compareTo(Env.ONE) > 0 && TotalLines.abs().compareTo(Env.ONE) > 0) {
					throw new IllegalStateException(
							"GrandTotal Or TotalLines not equle for Intercompany Sales and Purchase Invoice");
				}
			}
		}
		// end Rifat
		// ##################### Start: T20 ##################
		/**
		 * @author Rifat@ Sysnova
		 * @Date 10 sept 2014
		 * @Cause: This code is writing for send sms to customer when sales order is
		 *         completed. if customer's mobile number is found then only sent sms.
		 * @mail susbect: SMS of agent regarding credit feed delivery from
		 * 
		 */
		// Added by Shohorab to send sms confirmation during invoice complete.
		try {
			if (isSOTrx()) {
				int insert = sendConfirmationSMS();
				log.fine("" + insert + " sms sent.");
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		// rifat End
		// ##################### End: T20 ####################

		/*
		 * by ayesha for update AD_OrgTrx @11oct2023@
		 */
		if (isSOTrx()) {
			MInvoiceLine[] lines = getLines(false);
			for (int i = 0; i < lines.length; i++) {
				MInvoiceLine line = lines[i];
				if (line.getM_AttributeSetInstance_ID() > 0) {
					MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(),
							line.getM_AttributeSetInstance_ID(), get_TrxName());
					line.setAD_OrgTrx_ID(attr.getAD_Org_ID());
					if (!line.save()) {
						m_processMsg = "Line's AD_OrgTrx not update; " + line.getLine() + "_"
								+ line.getM_Product().getValue();
						return DocAction.STATUS_Invalid;
					}
				}
			}
		}
		// end

		BigDecimal invAmt = null;
		int baseCurrencyId = Env.getContextAsInt(getCtx(), Env.C_CURRENCY_ID);
		/**
		 * code added by Rifat LC usd rate should be enter by user at current rate Not
		 * from spot rate
		 */
		MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		MAcctSchema as = acctschemas[0];
		if (getC_Currency_ID() != as.getC_Currency_ID()) {
			BigDecimal conversionRate = getConversionRate();
			if (conversionRate.signum() != 1) {
				m_processMsg = "conversion Rate not found";
				return DocAction.STATUS_Invalid;
			}
			invAmt = conversionRate.multiply(getGrandTotal(true));
			int stdPrecision = MCurrency.getCostingPrecision(getCtx(), getC_Currency_ID());
			if (invAmt.scale() > stdPrecision)
				invAmt = invAmt.setScale(stdPrecision, BigDecimal.ROUND_HALF_UP);
		} else if (getC_Currency_ID() != baseCurrencyId && isOverrideCurrencyRate()) {
			invAmt = getGrandTotal(true).multiply(getCurrencyRate());
			int stdPrecision = MCurrency.getStdPrecision(getCtx(), baseCurrencyId);
			if (invAmt.scale() > stdPrecision)
				invAmt = invAmt.setScale(stdPrecision, RoundingMode.HALF_UP);
		} else {
			// code added by Rifat
			BigDecimal ConversionRate = getConversionRate();
			if (ConversionRate.signum() != 0) {
				m_processMsg = "Conversion Rate Not Allow for Local Currency. Conversion Rate should be Zero";
				return DocAction.STATUS_Invalid;
			}
			// end code added by Rifat

			invAmt = MConversionRate.convertBase(getCtx(), getGrandTotal(true), // CM adjusted
					getC_Currency_ID(), getDateAcct(), getC_ConversionType_ID(), getAD_Client_ID(), getAD_Org_ID());
		}
		// added by ayesha @02jun2025@ for transfer change to new file for BP lock issue
		// @26Sep2023@
		BPBalanceUpdate bpblnc = new BPBalanceUpdate();

		if (!isSOTrx())
			invAmt = invAmt.negate();

		boolean isBPBlncUpdated = bpblnc.updateBPBalance(get_TrxName(), invAmt, getC_BPartner_ID(), getC_Activity_ID());

		if (!isBPBlncUpdated) {
			m_processMsg = "Could not update Business Partner";
			return DocAction.STATUS_Invalid;
		}
		// end
		return DocAction.STATUS_Completed;

	}

	// ##################### Start: T20 ##################
	/**
	 * @author Rifat@ Sysnova
	 * @Date 10 sept 2014
	 * @Cause: This file is writing for send sms to customer when sales order is
	 *         completed. if customer's mobile number is found then only sent sms.
	 * @mail susbect: SMS of agent regarding credit feed delivery from
	 * 
	 */

	// private final String URL = "jdbc:postgresql://192.168.152.56:5432/adempiere";
	// //Rifat Pc
	private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms"; // JEnoki Server

	public int sendConfirmationSMS() throws SQLException {

		String mobile_number = " ";
		String type = "SOC";
		MActivity activity = new MActivity(Env.getCtx(), getC_Activity_ID(), get_TrxName());
		BigDecimal getTotal = getGrandTotal().setScale(2, BigDecimal.ROUND_CEILING);

		StringBuffer sql1 = new StringBuffer("");
		sql1 = new StringBuffer("");
		sql1.append("SELECT bpl.Phone " + " FROM " + " C_BPartner_Location bpl " + " WHERE bpl.C_BPartner_ID="
				+ getC_BPartner_ID()
				+ " AND bpl.IsActive='Y' AND bpl.Phone IS NOT NULL AND bpl.Phone LIKE '+8801%' AND char_length(bpl.Phone) = 14 "
				+ " AND bpl.AD_Client_ID = " + getAD_Client_ID() + " order by C_BPartner_Location_ID desc");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql1.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				mobile_number = rs.getString(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql1.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (mobile_number.length() != 14) {
			return 0;
		}
		BigDecimal totalQty = Env.ZERO;
		String uomName = "";
		MInvoiceLine[] oLines = getLines();// (true, null);
		for (int i = 0; i < oLines.length; i++) {
			MInvoiceLine oLine = oLines[i];
			totalQty = totalQty.add(oLine.getQtyInvoiced());
			MUOM uom = new MUOM(Env.getCtx(), oLine.getC_UOM_ID(), get_TrxName());
			uomName = uom.getX12DE355();
		}
		totalQty = totalQty.setScale(2, BigDecimal.ROUND_CEILING);
		// String sms_text="Thank you for your order("+getDocumentNo()+") of Tk.
		// "+getTotal+" for Kazi Farms "+activity.getName();
		String sms_text = "Thank you for your order invoice (" + getDocumentNo() + ") of " + totalQty + uomName + " "
				+ activity.getName() + " @ Tk. " + getTotal + " from Kazi Farms";

		java.sql.Connection myRemote = java.sql.DriverManager.getConnection(URL, "adempiere", "adempiere");
		int table_ID = -1;
		int totalInsertno = -1;
		java.sql.Connection conn = null;
		java.sql.Statement st = null;
		try {
			/*
			 * String sql = "SELECT nextval('outbox_id_seq')";
			 * 
			 * java.sql.Statement stmt = myRemote.createStatement(); java.sql.ResultSet rset
			 * = stmt.executeQuery(sql); while(rset.next()) { table_ID = rset.getInt(1); }
			 * stmt=null; rset=null;
			 */
			if (myRemote != null) {
				st = myRemote.createStatement();
				String sql = "INSERT INTO outbox (\"number\",\"text\",\"insertdate\",\"type\") " + "VALUES ('"
						+ mobile_number + "','" + sms_text + "',TO_DATE('" + getDateAcct() + "','YYYY-MM-DD'),'" + type
						+ "')";
				if (st != null)
					totalInsertno = st.executeUpdate(sql);
			}
		} catch (Exception e) {
			// TODO: handle exception
		}

		return totalInsertno;
	}

	// ##################### End: T20 ####################

	public static final String COLUMNNAME_ConversionRate = "ConversionRate";

	public void setConversionRate(BigDecimal ConversionRate) {
		set_ValueNoCheck(COLUMNNAME_ConversionRate, ConversionRate);
	}

	/**
	 * Get Grand Total.
	 * 
	 * @return Total amount of document
	 */
	public BigDecimal getConversionRate() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_ConversionRate);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	public static final String COLUMNNAME_Isinvoicefinancing = "Isinvoicefinancing";

	public void setIsinvoicefinancing(boolean Isinvoicefinancing) {
		set_ValueNoCheck(COLUMNNAME_Isinvoicefinancing, Boolean.valueOf(Isinvoicefinancing));
	}

	public boolean Isinvoicefinancing() {
		Object oo = get_Value(COLUMNNAME_Isinvoicefinancing);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public static final String COLUMNNAME_Vehicle_Reg_NO = "Vehicle_Reg_NO";

	public void setVehicle_Reg_NO(String CopyFrom) {
		set_Value(COLUMNNAME_Vehicle_Reg_NO, CopyFrom);
	}

	/**
	 * Get Copy From.
	 * 
	 * @return Copy From Record
	 */
	public String getVehicle_Reg_NO() {
		return (String) get_Value(COLUMNNAME_Vehicle_Reg_NO);
	}
	
	public static final String COLUMNNAME_DriverHelper = "DriverHelper";	
	public void setDriverHelper (String DriverHelper)
	{
		set_Value (COLUMNNAME_DriverHelper, DriverHelper);
	}
	public String getDriverHelper () 
	{
		return (String)get_Value(COLUMNNAME_DriverHelper);
	}


}
