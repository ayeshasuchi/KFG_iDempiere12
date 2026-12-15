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

	@Override
	public boolean createAutoConfirm(int p_M_PriceList_ID, int p_Inv_Bpartner_ID) {
		try {
			int p_M_InOut_ID = getM_InOut_ID();
			if (p_M_InOut_ID == 0) {
				m_processMsg = "No Shipment";
				return false;
			}

			MInOut ship = this;
			if (ship.get_ID() == 0) {
				m_processMsg = "Shipment not found";
				return false;
			}

			if (getC_Order_ID() > 1 && getC_Order().getC_DocType_ID() > 0) {
				MDocType dt = MDocType.get(getCtx(), getC_Order().getC_DocType_ID());
				if (dt.getName().equals("L/C Purchase Order")) {
					return true;
				}
			}

			MInvoiceExt invoice = new MInvoiceExt(ship.getCtx(), 0, ship.get_TrxName());
			invoice.setClientOrg(ship);
			invoice.setShipment(ship);
			invoice.setC_DocTypeTarget_ID();
			if (p_M_PriceList_ID != 0 && ship.getM_RMA_ID() != 0)
				invoice.setM_PriceList_ID(p_M_PriceList_ID);
			if (p_Inv_Bpartner_ID != 0)
				invoice.setC_BPartner_ID(p_Inv_Bpartner_ID);
			invoice.setDateInvoiced(getDateAcct());
			invoice.setDateAcct(getDateAcct());

			if (getC_Order_ID() > 1) {
				MOrder od = new MOrder(getCtx(), getC_Order_ID(), get_TrxName());
				invoice.set_ValueOfColumn("Supplier_Status", od.get_ValueAsString("Supplier_Status"));
			}

			if (!invoice.save()) {
				m_processMsg = "Cannot save Invoice";
				return false;
			}

			MInOutLine[] shipLines = ship.getLines(false);
			for (int i = 0; i < shipLines.length; i++) {
				MInOutLine sLine = shipLines[i];
				MInvoiceLineExt line = new MInvoiceLineExt(invoice);
				line.setShipLine(sLine);
				if (sLine.sameOrderLineUOM())
					line.setQtyEntered(sLine.getQtyEntered());
				else
					line.setQtyEntered(sLine.getMovementQty());
				line.setQtyInvoiced(sLine.getMovementQty());
				if (!line.save()) {
					m_processMsg = "Cannot save Invoice Line";
					return false;
				}
			}

			invoice.setDocAction(invoice.DOCACTION_Complete);
			boolean isProcessed = invoice.processIt(invoice.DOCACTION_Complete);
			if (isProcessed) {
				invoice.setDocStatus("CO");
				if (!invoice.save()) {
					m_processMsg = "Cannot save Invoice Line";
					return false;
				}
			} else {
				m_processMsg = "invoice not Completed";
				return false;
			}

			return invoice.getDocStatus().equals(invoice.DOCSTATUS_Completed);
		} catch (Exception e) {
			m_processMsg = e.getMessage();
			return false;
		}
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
