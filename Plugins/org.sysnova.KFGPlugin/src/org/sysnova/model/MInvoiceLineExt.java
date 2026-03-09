package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.MDocType;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MInvoiceLineExt extends MInvoiceLine{

	public MInvoiceLineExt(Properties ctx, int C_InvoiceLine_ID, String trxName) {
		super(ctx, C_InvoiceLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MInvoiceLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	public void setOrderLine (MOrderLine oLine)
	{
		super.setOrderLine(oLine);
		
		//##################### Start: T20 ##################
		///shyamal on 07-04-2018: if Fixed Asset Product, set the followings
		int assetGroupID=oLine.getM_Product().getM_Product_Category().getA_Asset_Group_ID();
		if(assetGroupID>0)
		{
			setA_CreateAsset(true);
			setA_CapvsExp("Cap");
			setA_Asset_Group_ID(assetGroupID);
		}
		///end shyamal
		//##################### End: T20 ####################		
	}
	
	@Override
	public void setShipLine (MInOutLine sLine)
	{
		super.setShipLine (sLine);
		
		//
		///shyamal on 06-07-2020: if Fixed Asset Product, set the followings
		int assetGroupID=sLine.getM_Product().getM_Product_Category().getA_Asset_Group_ID();
		if(sLine.getM_Product_ID()>0 && MProduct.PRODUCTTYPE_Asset.equals(sLine.getM_Product().getProductType()))
		{
			setA_CreateAsset(true);
			setA_CapvsExp("Cap");
			setA_Asset_Group_ID(assetGroupID);
		}
		///end shyamal
		
		int C_OrderLine_ID = sLine.getC_OrderLine_ID();
		if (C_OrderLine_ID != 0)
		{
			MOrderLine oLine = new MOrderLine (getCtx(), C_OrderLine_ID, get_TrxName());
			/**
			 * Rifat added 12 jun 2022
			 * TDS/VDS for Service/ product code
			 * Mail: Product, Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
			 */
			setTDSexcluding(oLine.getTDSexcluding());
			setTDSIncluding(oLine.getTDSIncluding());
			setTDSexempted(oLine.getTDSexempted());
			setVDSexcluding(oLine.getVDSexcluding());
			setVDSIncluding(oLine.getVDSIncluding());
			setVDSexempted(oLine.getVDSexempted());
			setVATRate(oLine.getVATRate());
			setIsTariffRate(oLine.isTariffRate());
			//Rifat End
			
		}
	}
	
	@Override
	protected boolean beforeSave(boolean newRecord) {
		boolean parentComplete = getParent().isComplete();
		boolean isReversal = getParent().isReversal();
		 if (!parentComplete && !isReversal) {  // do not change things when parent is complete
			//##################### Start: T20 ##################
				/*
				 *  Validations if No Product or Charge or Price or Quantity
				 *  Masud@Sysnova  07-Jun-2011  
				 */
				
				if(getC_Charge_ID() ==0 && getM_Product_ID() == 0)
				{
					System.out.println("No product or charge. Line Cannot be save");
					log.saveError("", Msg.translate(getCtx(), "No product or charge. Line Cannot be save"));
					return false;			 
				}		
			
				//if(getParent().getDocStatus().equals("DR") && getLine()<9000000 && getC_InvoiceLine_ID()==0 )
				if(getParent().getDocStatus().equals("DR") && getLine()<8000000)
				{
					if(getParent().getDocAction().equals("VO") || getParent().getDocAction().equals("RE"))
					{
					}
					else{
					   if(getPriceActual().compareTo(Env.ZERO)==0)
						{
							System.out.println("No Price.Line Cannot be save");
							log.saveError("", Msg.translate(getCtx(), "No Price.Line Cannot be save"));
							return false;
						}
						if(getQtyInvoiced().compareTo(Env.ZERO)==0)
						{
							System.out.println("No Quantity Invocied.Line Cannot be save");
							log.saveError("", Msg.translate(getCtx(), "No Quantity Invocied.Line Cannot be save"));
							return false;
						}
					}
				} //end masud 
				//##################### End: T20 ####################
				//==========================================Ayesha 13/06/2020
				
				 ///shyamal on 26-02-2020: when select project also select phase, task 
				if(getC_Project_ID()>0 && (getM_Product().getProductType().equals("S")))
				{
					if(getC_ProjectPhase_ID()<=0)
					{
						log.saveError("", Msg.translate(getCtx(), "Select Project Phase"));
						return false;
					}
					if(getC_ProjectPhase_ID()>0)
					{
						if(getC_ProjectTask_ID()<=0)
						{
							log.saveError("", Msg.translate(getCtx(), "Select Project Task"));
							return false;
						}
					}
					if(getC_ProjectTask_ID()>0)
					{
						if(getC_ProjectLine_ID()<=0)
						{
							log.saveError("", Msg.translate(getCtx(), "Select Project Line"));
							return false;
						}
					}
				}
		        //end shyamal
				
				//================================================Ayesha 13/06/2020
				
				//##################### Start: T20 ##################
				/**
				 * Landed cost calculation for Average Invoice Costing Method
				 * @Mail: Landed cost calculation_Draft (Revised)
				 * @Date: 14 May 2019
				 * @author Rifat
				 * 
				 */
				if(getC_Invoice().getC_Order_ID()>1 && getC_Invoice().getC_Order().getC_DocType_ID()>0){
					MDocType dt = MDocType.get(getCtx(), getC_Invoice().getC_Order().getC_DocType_ID());
					if (dt.getName().equals("L/C Purchase Order")){
						if(getC_OrderLine_ID()<1 && getM_Product_ID()>0 && MProduct.PRODUCTTYPE_Item.equals(getM_Product().getProductType())){
							log.saveError("Warning:","In InvoiceLine, C_OrderLine_ID Not Found For L/C Purchase Order");
							return false;
						}
						boolean retValue=LandedCostForAvgCost.getIssettlementBOL(getC_Invoice().getT_Inv_ID(),get_TrxName());
						if(retValue){
							setIssettlement(true);
						}
						else{
							setIssettlement(false);
						}
					}
				}
				//Landed cost calculation End
				//##################### End: T20 ####################
		 }
		 super.beforeSave(newRecord);
		 
		/**
		 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
		 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
		 */
		if (getC_OrderLine_ID() > 1) {
			MOrderLine oLine = new MOrderLine(Env.getCtx(), getC_OrderLine_ID(), get_TrxName());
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
						log.saveError("", Msg.translate(getCtx(), "TDS Not Setup In This Product: "
								+ m_prod.getValue() + "-" + m_prod.getName() + "." + " Line: " + getLine()));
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


	protected boolean findProductTDS(int M_Product_ID){
		
		boolean found=false;
		StringBuffer sql2 = new StringBuffer("");
		int T_ProductTDS_ID=0;
		sql2.append(
				"select T_TDS_ID from m_Product mp" +
				" where T_TDS_ID>1 and M_Product_ID="+M_Product_ID );
			try
			{
				PreparedStatement pstmt2 = DB.prepareStatement(sql2.toString(), get_TrxName());
				ResultSet rs2 = pstmt2.executeQuery();
				if (rs2.next())
				{
					T_ProductTDS_ID=rs2.getInt(1);
				}
				rs2.close();
				pstmt2.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql2.toString(), e);
			}
			if(T_ProductTDS_ID>1){
				return true;
			}
		return found;
	}

}
