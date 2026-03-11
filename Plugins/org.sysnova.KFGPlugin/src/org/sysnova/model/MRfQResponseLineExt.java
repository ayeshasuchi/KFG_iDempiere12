package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.MProduct;
import org.compiere.model.MRfQResponseLine;
import org.compiere.model.X_C_RfQLine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MRfQResponseLineExt extends MRfQResponseLine {

	public MRfQResponseLineExt(Properties ctx, int C_RfQResponseLine_ID, String trxName) {
		super(ctx, C_RfQResponseLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MRfQResponseLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {

		if (getNegotiatedPrice().signum() == 1 || getPrice().signum() == 1) {
			X_C_RfQLine rfql = new X_C_RfQLine(Env.getCtx(), getC_RfQLine_ID(), get_TrxName());
			//
			/**
			 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
			 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
			 */
			int TDSCount = 0;
			int VDSCount = 0;
			boolean TDSexempted = getTDSexempted();
			boolean TDSIncluding = getTDSIncluding();
			boolean TDSexcluding = getTDSexcluding();
			if (TDSIncluding) {

				TDSCount++;
			}
			if (TDSexcluding) {

				TDSCount++;
			}
			if (TDSCount == 1) {
				if (rfql.getM_Product_ID() != 0) {
					boolean isTDS = findProductTDS(rfql.getM_Product_ID());
					if (!isTDS) {
						MProduct m_prod = MProduct.get(getCtx(), rfql.getM_Product_ID());
						log.saveError("", Msg.translate(getCtx(), "TDS Not Setup In This Product: " + m_prod.getValue()
								+ "-" + m_prod.getName() + "." + " Line: " + getRfQLine()));
						return false;
					}
				}
			}
			if (TDSexempted) {
				TDSCount++;
			}

			if (TDSCount == 0) {
				log.saveError("", Msg.translate(getCtx(), "TDS Not Selected"));
				return false;
			} else if (TDSCount > 1) {
				log.saveError("", Msg.translate(getCtx(), "Multiple TDS Selection Not Allowed"));
				return false;
			}

			boolean VDSexcluding = getVDSexcluding();
			boolean VDSexempted = getVDSexempted();
			boolean VDSIncluding = getVDSIncluding();
			if (VDSexcluding) {
				VDSCount++;
			}
			if (VDSIncluding) {
				VDSCount++;
			}
			if (VDSCount == 1) {
				if (rfql.getM_Product_ID() != 0) {
					String VatRate = getVATRate();
					BigDecimal vatrate = Env.ZERO;
					try {
						vatrate = new BigDecimal("" + VatRate);
					} catch (Exception e) {
						log.saveError("", Msg.translate(getCtx(), "VAT Rate Not Selected"));
						return false;
					}
				}
			}
			if (VDSexempted) {
				VDSCount++;
			}
			if (VDSCount == 0) {
				log.saveError("", Msg.translate(getCtx(), "VDS Not Selected"));
				return false;
			} else if (VDSCount > 1) {
				log.saveError("", Msg.translate(getCtx(), "Multiple VDS Selection Not Allowed"));
				return false;
			}
		}
		// Rifat end

		return super.beforeSave(newRecord);

	}

	protected boolean findProductTDS(int M_Product_ID) {

		boolean found = false;
		StringBuffer sql2 = new StringBuffer("");
		int T_ProductTDS_ID = 0;
		sql2.append("select T_TDS_ID from m_Product mp" + " where T_TDS_ID>1 and M_Product_ID=" + M_Product_ID);
		try {
			PreparedStatement pstmt2 = DB.prepareStatement(sql2.toString(), get_TrxName());
			ResultSet rs2 = pstmt2.executeQuery();
			if (rs2.next()) {
				T_ProductTDS_ID = rs2.getInt(1);
			}
			rs2.close();
			pstmt2.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql2.toString(), e);
		}
		if (T_ProductTDS_ID > 1) {
			return true;
		}
		return found;
	}

	//

	public static final String COLUMNNAME_Price = "Price";
	public static final String COLUMNNAME_PricePO = "PricePO";
	public static final String COLUMNNAME_C_BPartner_ID = "C_BPartner_ID";
	public static final String COLUMNNAME_Description1 = "Description1";
	public static final String COLUMNNAME_Description2 = "Description2";
	/**
	 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
	 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
	 */
	/** Column name IsTariffRate */
	public static final String COLUMNNAME_IsTariffRate = "IsTariffRate";
	public static final String COLUMNNAME_VATRate = "VATRate";
	public static final String COLUMNNAME_TDSexempted = "TDSexempted";
	public static final String COLUMNNAME_TDSIncluding = "TDSIncluding";
	public static final String COLUMNNAME_TDSexcluding = "TDSexcluding";
	public static final String COLUMNNAME_VDSexempted = "VDSexempted";
	public static final String COLUMNNAME_VDSIncluding = "VDSIncluding";
	public static final String COLUMNNAME_VDSexcluding = "VDSexcluding";

	public void setPrice(BigDecimal Price) {
		set_Value(COLUMNNAME_Price, Price);
	}

	/**
	 * Get Price.
	 * 
	 * @return Price
	 */
	public BigDecimal getPrice() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Price);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	public void setNegotiatedPrice(BigDecimal PricePO) {
		set_Value(COLUMNNAME_PricePO, PricePO);
	}

	public BigDecimal getNegotiatedPrice() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_PricePO);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	public void setC_BPartner_ID(int C_BPartner_ID) {
		if (C_BPartner_ID < 1)
			set_Value(COLUMNNAME_C_BPartner_ID, null);
		else
			set_Value(COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/**
	 * Get Business Partner .
	 * 
	 * @return Identifies a Business Partner
	 */
	public int getC_BPartner_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/// shyamal

	/**
	 * Set Description1.
	 * 
	 * @param Description1 Optional short description1 of the record
	 */
	public void setDescription1(String Description1) {
		set_Value(COLUMNNAME_Description1, Description1);
	}

	/**
	 * Get Description1.
	 * 
	 * @return Optional short description1 of the record
	 */
	public String getDescription1() {
		return (String) get_Value(COLUMNNAME_Description1);
	}

	/**
	 * Set Description2.
	 * 
	 * @param Description2 Optional short description2 of the record
	 */
	public void setDescription2(String Description2) {
		set_Value(COLUMNNAME_Description2, Description2);
	}

	/**
	 * Get Description2.
	 * 
	 * @return Optional short description2 of the record
	 */
	public String getDescription2() {
		return (String) get_Value(COLUMNNAME_Description2);
	}

	/**
	 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
	 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
	 */
	public void setVATRate(String VATRate) {

		set_Value(COLUMNNAME_VATRate, VATRate);
	}

	/**
	 * Get VAT Rate.
	 * 
	 * @return VAT Rate
	 */
	public String getVATRate() {
		return (String) get_Value(COLUMNNAME_VATRate);
	}

	/**
	 * Set Is Tariff Rate.
	 * 
	 * @param IsTariffRate Is Tariff Rate
	 */
	public void setIsTariffRate(boolean IsTariffRate) {
		set_Value(COLUMNNAME_IsTariffRate, Boolean.valueOf(IsTariffRate));
	}

	/**
	 * Get Is Tariff Rate.
	 * 
	 * @return Is Tariff Rate
	 */
	public boolean isTariffRate() {
		Object oo = get_Value(COLUMNNAME_IsTariffRate);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSexempted(boolean TDSexempted) {
		set_ValueNoCheck(COLUMNNAME_TDSexempted, Boolean.valueOf(TDSexempted));
	}

	public boolean getTDSexempted() {
		Object oo = get_Value(COLUMNNAME_TDSexempted);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSIncluding(boolean TDSIncluding) {
		set_ValueNoCheck(COLUMNNAME_TDSIncluding, Boolean.valueOf(TDSIncluding));
	}

	public boolean getTDSIncluding() {
		Object oo = get_Value(COLUMNNAME_TDSIncluding);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSexcluding(boolean TDSexcluding) {
		set_ValueNoCheck(COLUMNNAME_TDSexcluding, Boolean.valueOf(TDSexcluding));
	}

	public boolean getTDSexcluding() {
		Object oo = get_Value(COLUMNNAME_TDSexcluding);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSexempted(boolean VDSexempted) {
		set_ValueNoCheck(COLUMNNAME_VDSexempted, Boolean.valueOf(VDSexempted));
	}

	public boolean getVDSexempted() {
		Object oo = get_Value(COLUMNNAME_VDSexempted);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSIncluding(boolean VDSIncluding) {
		set_ValueNoCheck(COLUMNNAME_VDSIncluding, Boolean.valueOf(VDSIncluding));
	}

	public boolean getVDSIncluding() {
		Object oo = get_Value(COLUMNNAME_VDSIncluding);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSexcluding(boolean VDSexcluding) {
		set_ValueNoCheck(COLUMNNAME_VDSexcluding, Boolean.valueOf(VDSexcluding));
	}

	public boolean getVDSexcluding() {
		Object oo = get_Value(COLUMNNAME_VDSexcluding);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

}
