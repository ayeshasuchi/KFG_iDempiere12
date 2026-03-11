package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.I_C_ProjectLine;
import org.compiere.model.MDocType;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.MTable;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MInvoiceLineExt extends MInvoiceLine {

	public MInvoiceLineExt(Properties ctx, int C_InvoiceLine_ID, String trxName) {
		super(ctx, C_InvoiceLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInvoiceLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInvoiceLineExt(MInvoice invoice) {
		super(invoice);
		// TODO Auto-generated constructor stub
	}

	@Override
	public void setOrderLine(MOrderLine oLine) {
		super.setOrderLine(oLine);

		// ##################### Start: T20 ##################
		/// shyamal on 07-04-2018: if Fixed Asset Product, set the followings
		int assetGroupID = oLine.getM_Product().getM_Product_Category().getA_Asset_Group_ID();
		if (assetGroupID > 0) {
			setA_CreateAsset(true);
			setA_CapvsExp("Cap");
			setA_Asset_Group_ID(assetGroupID);
		}
		/// end shyamal
		// ##################### End: T20 ####################
	}

	@Override
	public void setShipLine(MInOutLine sLine) {
		super.setShipLine(sLine);

		//
		/// shyamal on 06-07-2020: if Fixed Asset Product, set the followings
		int assetGroupID = sLine.getM_Product().getM_Product_Category().getA_Asset_Group_ID();
		if (sLine.getM_Product_ID() > 0 && MProduct.PRODUCTTYPE_Asset.equals(sLine.getM_Product().getProductType())) {
			setA_CreateAsset(true);
			setA_CapvsExp("Cap");
			setA_Asset_Group_ID(assetGroupID);
		}
		/// end shyamal

		int C_OrderLine_ID = sLine.getC_OrderLine_ID();
		if (C_OrderLine_ID != 0) {
			MOrderLineExt oLine = new MOrderLineExt(getCtx(), C_OrderLine_ID, get_TrxName());
			/**
			 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
			 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
			 */
			setTDSexcluding(oLine.getTDSexcluding());
			setTDSIncluding(oLine.getTDSIncluding());
			setTDSexempted(oLine.getTDSexempted());
			setVDSexcluding(oLine.getVDSexcluding());
			setVDSIncluding(oLine.getVDSIncluding());
			setVDSexempted(oLine.getVDSexempted());
			setVATRate(oLine.getVATRate());
			setIsTariffRate(oLine.isTariffRate());
			// Rifat End

		}
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {
		boolean parentComplete = getParent().isComplete();
		boolean isReversal = getParent().isReversal();
		if (!parentComplete && !isReversal) { // do not change things when parent is complete
			// ##################### Start: T20 ##################
			/*
			 * Validations if No Product or Charge or Price or Quantity Masud@Sysnova
			 * 07-Jun-2011
			 */

			if (getC_Charge_ID() == 0 && getM_Product_ID() == 0) {
				System.out.println("No product or charge. Line Cannot be save");
				log.saveError("", Msg.translate(getCtx(), "No product or charge. Line Cannot be save"));
				return false;
			}

			// if(getParent().getDocStatus().equals("DR") && getLine()<9000000 &&
			// getC_InvoiceLine_ID()==0 )
			if (getParent().getDocStatus().equals("DR") && getLine() < 8000000) {
				if (getParent().getDocAction().equals("VO") || getParent().getDocAction().equals("RE")) {
				} else {
					if (getPriceActual().compareTo(Env.ZERO) == 0) {
						System.out.println("No Price.Line Cannot be save");
						log.saveError("", Msg.translate(getCtx(), "No Price.Line Cannot be save"));
						return false;
					}
					if (getQtyInvoiced().compareTo(Env.ZERO) == 0) {
						System.out.println("No Quantity Invocied.Line Cannot be save");
						log.saveError("", Msg.translate(getCtx(), "No Quantity Invocied.Line Cannot be save"));
						return false;
					}
				}
			} // end masud
				// ##################### End: T20 ####################
				// ==========================================Ayesha 13/06/2020

			/// shyamal on 26-02-2020: when select project also select phase, task
			if (getC_Project_ID() > 0 && (getM_Product().getProductType().equals("S"))) {
				if (getC_ProjectPhase_ID() <= 0) {
					log.saveError("", Msg.translate(getCtx(), "Select Project Phase"));
					return false;
				}
				if (getC_ProjectPhase_ID() > 0) {
					if (getC_ProjectTask_ID() <= 0) {
						log.saveError("", Msg.translate(getCtx(), "Select Project Task"));
						return false;
					}
				}
				if (getC_ProjectTask_ID() > 0) {
					if (getC_ProjectLine_ID() <= 0) {
						log.saveError("", Msg.translate(getCtx(), "Select Project Line"));
						return false;
					}
				}
			}
			// end shyamal

			// ================================================Ayesha 13/06/2020

			// ##################### Start: T20 ##################
			/**
			 * Landed cost calculation for Average Invoice Costing Method
			 * 
			 * @Mail: Landed cost calculation_Draft (Revised)
			 * @Date: 14 May 2019
			 * @author Rifat
			 * 
			 */
			if (getC_Invoice().getC_Order_ID() > 1 && getC_Invoice().getC_Order().getC_DocType_ID() > 0) {
				MDocType dt = MDocType.get(getCtx(), getC_Invoice().getC_Order().getC_DocType_ID());
				if (dt.getName().equals("L/C Purchase Order")) {
					if (getC_OrderLine_ID() < 1 && getM_Product_ID() > 0
							&& MProduct.PRODUCTTYPE_Item.equals(getM_Product().getProductType())) {
						log.saveError("Warning:", "In InvoiceLine, C_OrderLine_ID Not Found For L/C Purchase Order");
						return false;
					}
					
					MInvoiceExt inv = new MInvoiceExt(Env.getCtx(), getC_Invoice_ID(), get_TrxName());					
					boolean retValue = LandedCostForAvgCost.getIssettlementBOL(inv.get_ValueAsInt("T_Inv_ID"),
							get_TrxName());
					if (retValue) {
						setIssettlement(true);
					} else {
						setIssettlement(false);
					}
				}
			}
			// Landed cost calculation End
			// ##################### End: T20 ####################
		}
		super.beforeSave(newRecord);

		/**
		 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
		 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
		 */
		if (getC_OrderLine_ID() > 1) {
			MOrderLineExt oLine = new MOrderLineExt(Env.getCtx(), getC_OrderLine_ID(), get_TrxName());
			setTDSexcluding(oLine.getTDSexcluding());
			setTDSIncluding(oLine.getTDSIncluding());
			setTDSexempted(oLine.getTDSexempted());
			setVDSexcluding(oLine.getVDSexcluding());
			setVDSIncluding(oLine.getVDSIncluding());
			setVDSexempted(oLine.getVDSexempted());
			setVATRate(oLine.getVATRate());
			setIsTariffRate(oLine.isTariffRate());
		}
		if (!m_IsSOTrx) {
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
				if (getM_Product_ID() != 0) {
					boolean isTDS = findProductTDS(getM_Product_ID());
					if (!isTDS) {
						MProduct m_prod = MProduct.get(getCtx(), getM_Product_ID());
						log.saveError("", Msg.translate(getCtx(), "TDS Not Setup In This Product: " + m_prod.getValue()
								+ "-" + m_prod.getName() + "." + " Line: " + getLine()));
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
				if (getM_Product_ID() != 0) {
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
		if (m_IsSOTrx) {
			setTDSexempted(true);
			setVDSexempted(true);
		} // Rifat end

		return true;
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
	/**
	 * Landed cost calculation for Average Invoice Costing Method
	 * 
	 * @Mail: Landed cost calculation_Draft (Revised)
	 * @Date: 14 May 2019
	 * @author Rifat
	 * 
	 */
	/** Column name IsApproved */
	public static final String COLUMNNAME_Issettlement = "Issettlement";
	/**
	 * Set Vat Amount. Rifat Added 30-08-16 AIT and Vat
	 */
	/** Column name TaxAmt */
	public static final String COLUMNNAME_VatAmt = "VatAmt";

	/** Column name C_ProjectLine_ID */
	public static final String COLUMNNAME_C_ProjectLine_ID = "C_ProjectLine_ID";

	// ===================Ayesha 13/06/2020

	/** Column name HR_Employee_Function_ID */
	public static final String COLUMNNAME_HR_Employee_Function_ID = "HR_Employee_Function_ID";

	/**
	 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
	 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
	 */
	/** Column name IsTariffRate */
	public static final String COLUMNNAME_IsTariffRate = "IsTariffRate";

	/** Column name VATRate */
	public static final String COLUMNNAME_VATRate = "VATRate";

	public static final String COLUMNNAME_TDSexempted = "TDSexempted";

	/** Column name TDSIncluding */
	public static final String COLUMNNAME_TDSIncluding = "TDSIncluding";

	/** Column name TDSexcluding */
	public static final String COLUMNNAME_TDSexcluding = "TDSexcluding";

	/** Column name VDSexempted */
	public static final String COLUMNNAME_VDSexempted = "VDSexempted";

	/** Column name VDSIncluding */
	public static final String COLUMNNAME_VDSIncluding = "VDSIncluding";

	/** Column name TDSexcluding */
	public static final String COLUMNNAME_VDSexcluding = "VDSexcluding";

	public static final String COLUMNNAME_calculatedVAT_Amt = "calculatedVAT_Amt";

	/** Column name Tax_ID */
	public static final String COLUMNNAME_T_TDSSlab_ID = "T_TDSSlab_ID";
	// Rifat End

	/** Column name Law */
	public static final String COLUMNNAME_Law = "Law";

	public static final String COLUMNNAME_T_TDS_ID = "T_TDS_ID";

	/**
	 * Landed cost calculation for Average Invoice Costing Method
	 * 
	 * @Mail: Landed cost calculation_Draft (Revised)
	 * @Date: 14 May 2019
	 * @author Rifat
	 * 
	 */
	public void setIssettlement(boolean Issettlement) {
		set_ValueNoCheck(COLUMNNAME_Issettlement, Boolean.valueOf(Issettlement));
	}

	/**
	 * Get Approved.
	 * 
	 * @return Indicates if this document requires approval
	 */
	public boolean Issettlement() {
		Object oo = get_Value(COLUMNNAME_Issettlement);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set Vat Amount. Rifat Added 30-08-16 AIT and Vat
	 * 
	 * @param TaxAmt Tax Amount for a document
	 */
	public void setVatAmt(BigDecimal VatAmt) {
		set_Value(COLUMNNAME_VatAmt, VatAmt);
	}

	/**
	 * Get Tax Amount.
	 * 
	 * @return Tax Amount for a document
	 */
	public BigDecimal getVatAmt() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_VatAmt);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}// Rifat End
		// ##################### End: T20 ####################

	/// -==============================================Ayesha 13/06/2020

	/// project Line
	public I_C_ProjectLine getC_ProjectLine() throws RuntimeException {
		return (I_C_ProjectLine) MTable.get(getCtx(), I_C_ProjectLine.Table_Name).getPO(getC_ProjectLine_ID(),
				get_TrxName());
	}

	/**
	 * Set Project Line.
	 * 
	 * @param C_ProjectLine_ID Actual Project Line in a Phase
	 */
	public void setC_ProjectLine_ID(int C_ProjectLine_ID) {
		if (C_ProjectLine_ID < 1)
			set_ValueNoCheck(COLUMNNAME_C_ProjectLine_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_C_ProjectLine_ID, Integer.valueOf(C_ProjectLine_ID));
	}

	/**
	 * Get Project Line.
	 * 
	 * @return Actual Project Line in a Phase
	 */
	public int getC_ProjectLine_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_ProjectLine_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

 	public void setHR_Employee_Function_ID(int HR_Employee_Function_ID) {
		if (HR_Employee_Function_ID < 1)
			set_ValueNoCheck(COLUMNNAME_HR_Employee_Function_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_HR_Employee_Function_ID, Integer.valueOf(HR_Employee_Function_ID));

	}

 	public int getHR_Employee_Function_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HR_Employee_Function_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	// ===========================================Ayesha 13/06/2020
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

	public void setcalculatedVAT_Amt(BigDecimal calculatedVAT_Amt) {
		set_Value(COLUMNNAME_calculatedVAT_Amt, calculatedVAT_Amt);
	}

	/**
	 * Get Tax Amount.
	 * 
	 * @return Tax Amount for a document
	 */
	public BigDecimal getcalculatedVAT_Amt() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_calculatedVAT_Amt);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	public void setT_TDSSlab_ID(int T_TDSSlab_ID) {
		set_Value(COLUMNNAME_T_TDSSlab_ID, Integer.valueOf(T_TDSSlab_ID));
	}

	/**
	 * Get Costing Precision.
	 * 
	 * @return Rounding used costing calculations
	 */
	public int getT_TDSSlab_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_TDSSlab_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	// Rifat End

	/**
	 * Set Description.
	 * 
	 * @param Description Optional short description of the record
	 */
	public void setLaw(String Law) {
		set_Value(COLUMNNAME_Law, Law);
	}

	/**
	 * Get Law.
	 * 
	 * @return Optional short description of the record
	 */
	public String getLaw() {
		return (String) get_Value(COLUMNNAME_Law);
	}

	public void setT_TDS_ID(int T_TDS_ID) {
		set_Value(COLUMNNAME_T_TDS_ID, Integer.valueOf(T_TDS_ID));
	}

	/**
	 * Get T_TDS_ID
	 * 
	 * @return T_TDS_ID
	 */
	public int getT_TDS_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_TDS_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

}
