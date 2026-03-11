package org.sysnova.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.process.DocAction;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MInOutExt extends MInOut{

	public MInOutExt(Properties ctx, int M_InOut_ID, String trxName) {
		super(ctx, M_InOut_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInOutExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	//
	
	@Override
	protected boolean beforeSave(boolean newRecord) {
		
		/*
		 * by ayesha@10oct2023@ to check with PO Org
		 */

		if(getC_Order_ID() > 0 && getRef_InOut_ID() <= 0) {
			MOrder mOrder = new MOrder(getCtx(), getC_Order_ID(), get_TrxName());

			if(getAD_Org_ID() != mOrder.getAD_Org_ID()) {				
				log.saveError("OrgConflict with PO", "");
				return false;
			}
		}		
		//end 
		
		 super.beforeSave(newRecord);
		 
		// ##################### Start: T20 ##################
		// Strat Ayesha 31/05/2020
		/**
		 * Landed cost calculation for Average Invoice Costing Method
		 * 
		 * @Mail: Landed cost calculation_Draft (Revised)
		 * @Date: 14 May 2019
		 * @author Rifat
		 * 
		 */
		if (getC_Order().getC_DocType_ID() > 0) {
			MDocType dt = MDocType.get(getCtx(), getC_Order().getC_DocType_ID());
			if (dt.getName().equals("L/C Purchase Order")) {
				if (getT_Inv_ID() < 1) {
					log.saveError("FillMandatory",
							"Under Shipment Document For Lc MR. Please contact With Commercial Department.");
					return false;
				}
			}
		}
		// Ayesha 31/05/2020
		// Landed cost calculation End

		// ##################### End: T20 ####################

		return true;
 	}
	
	//
	@Override
	public String completeIt()
	{
		super.completeIt();

		return DocAction.STATUS_Completed;		
	
	}		
	
	// ##################### Start: T20 ##################

	/**
	 * Landed cost calculation for Average Invoice Costing Method
	 * @Mail: Landed cost calculation_Draft (Revised)
	 * @Date: 14 May 2019
	 * @author Rifat
	 * 
	 */
	public static final String COLUMNNAME_T_Inv_ID = "T_Inv_ID";
	public void setT_Inv_ID (int T_Inv_ID)
	{
		if (T_Inv_ID < 1) 
			set_Value (COLUMNNAME_T_Inv_ID, null);
		else 
			set_Value (COLUMNNAME_T_Inv_ID, Integer.valueOf(T_Inv_ID));
	}
	public int getT_Inv_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Inv_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}	
	//Rifat End Landed cost

	public static final String COLUMNNAME_Vehicle_Reg_No = "Vehicle_Reg_No";	 	
	public static final String COLUMNNAME_Vehicle_Type = "Vehicle_Type";
    public static final String COLUMNNAME_LoadUnLoad_BP_ID = "LoadUnLoad_BP_ID";

	public void setVehicle_Reg_No(String Vehicle_Reg_No) {
		set_Value (COLUMNNAME_Vehicle_Reg_No, Vehicle_Reg_No);
		
	}

 	public String getVehicle_Reg_No() {
		return (String)get_Value(COLUMNNAME_Vehicle_Reg_No);
	}

 	public void setVehicle_Type(String Vehicle_Type) {
		set_Value (COLUMNNAME_Vehicle_Type, Vehicle_Type);
		
	}

 	public String getVehicle_Type() {
		return (String)get_Value(COLUMNNAME_Vehicle_Type);
	}
	
	/** Set Business Partner .
	@param LoadUnLoad_BP_ID
	Identifies a Business Partner
        */
	public void setLoadUnLoad_BP_ID (int LoadUnLoad_BP_ID)
	{
		if (LoadUnLoad_BP_ID < 1) 
			set_Value (COLUMNNAME_LoadUnLoad_BP_ID, null);
		else 
			set_Value (COLUMNNAME_LoadUnLoad_BP_ID, Integer.valueOf(LoadUnLoad_BP_ID));
	}
	
	/** Get Business Partner .
		@return Identifies a Business Partner
	  */
	public int getLoadUnLoad_BP_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LoadUnLoad_BP_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

    
}
