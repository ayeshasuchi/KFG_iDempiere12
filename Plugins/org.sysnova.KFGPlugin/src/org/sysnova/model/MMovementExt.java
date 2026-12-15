package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.MDocType;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MUser;
import org.compiere.process.DocAction;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MMovementExt extends MMovement {

	public MMovementExt(Properties ctx, int M_Movement_ID, String trxName) {
		super(ctx, M_Movement_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MMovementExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {

		// Muntasim 23 May 09
		String isPeriodOpen = "";
		try {
			isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. " + isPeriodOpen;
				log.saveError("Error", isPeriodOpen);
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.saveError("Error", e.getMessage());
			return false;
		}

		//return beforeSave(newRecord);//rifat blocked
		return super.beforeSave(newRecord);
	}

	@Override
	public String completeIt() {
		// =====Ayesha for cbf not allow complete from window
		if (this.getM_Batch_ID() > 0) {
			if (!isReversal()) {
				System.out.println("tst: " + this.getDocAction());
				if (this.getDocAction().equals(DOCACTION_Complete)) {

					if (get_TrxName().contains("CBFProductReceive") || get_TrxName().contains("KOrgPrdMov")) {

					} else {
						m_processMsg = "CBF Movement Document cannot be completed from window";
						return DocAction.STATUS_Drafted;
					}
				}
			}

		}
		// end

		MMovementLine line = null;
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name"); // added by shusmita
		MMovementLine[] lines = getLines(false);
		for (int i = 0; i < lines.length; i++) {
			// MMovementLine line = lines[i]; //coments by shyamal
			/*
			 * Code added by shyamal At the time of complete to check available inventory
			 * when user try to use with 2 separate window
			 */
			line = lines[i];

			if (ifNotPossiblemove(line)) {
				m_processMsg = "Movement Qty can't be zero";
				return DocAction.STATUS_Drafted;
			}

			else if (!AD_Role_Name.startsWith("Physical Inventory Adjustment")) // added by shusmita
			{
				if (!isAdminKFG() && !isProductAvailable(line)) {
					m_processMsg = "Insufficient Product Qty For Line No: " + line.getLine();
					return DocAction.STATUS_Drafted;
				}
			}
			// end shyamal
		}

		return super.completeIt();
	}

	/**
	 * ifNotPossibleIntUse
	 * 
	 * @param line
	 * @date 30 May 2009
	 * @return true/false
	 */
	public boolean ifNotPossiblemove(MMovementLine line) {
		boolean ifNotPossiblemove = false;
		if (line.getMovementQty().signum() == 0) // !isAdminKFG() &&
		{
			ifNotPossiblemove = true;
		}
		return ifNotPossiblemove;
	} //

	/**
	 * ifAdminKFG
	 * 
	 * @date 31 May 2009
	 * @return true/false
	 */
	public boolean isAdminKFG() {
		boolean isAdminKFG=false;
		int AD_User_ID=Env.getAD_User_ID(Env.getCtx());
		MUser mUser=new MUser(Env.getCtx(),AD_User_ID,get_TrxName());
		String userName=mUser.getNameOfUser(AD_User_ID);
		if(userName!=null && userName.equals("AdminKFG"))
		{
			isAdminKFG=true;
		}
		return isAdminKFG;
	}

	/**
	 * isProductAvailable
	 * 
	 * @author Muntasim
	 * @date 30 May 2009
	 * @return true/false
	 */
	public boolean isProductAvailable(MMovementLine line) {
		boolean isProductAvailable=false;
		
		boolean isASIMandatory=false;
		int M_Product_ID=line.getM_Product_ID();
		int M_Locator_ID=line.getM_Locator_ID();
		int AD_Org_ID=getAD_Org_ID();
		///shyamal on 2021-01-14: when reverse check availability for locatorTo
		String des=getDescription();
		if(des != null && des.contains("{->"))
		{
			M_Locator_ID=line.getM_LocatorTo_ID();
			AD_Org_ID=line.getM_LocatorTo().getAD_Org_ID();
		}
		//end
		MProduct product = MProduct.get(getCtx(), M_Product_ID);
		if (product != null && product.isASIMandatory(isSOTrx(line)))
		{
			isASIMandatory=true;
		}
		//getM_AttributeSetInstance_ID()
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
		"SELECT"+ 
		//-- Product
		" s.M_Product_ID,p.Value,"+  //1,2,3
		//--  Locator
		" s.M_Locator_ID, "+// 4
		//-- Storage
		" coalesce(sum(s.QtyOnHand), 0) AS QtyAvailable"+ //5 
		//" FROM M_Storage s"+   //Ayesha
		" FROM M_StorageOnHand s"+
		" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
		" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
		//get data by organization and location
		" WHERE " +
		" s.AD_Org_ID="+AD_Org_ID+" AND " +
		" s.M_Locator_ID="+M_Locator_ID+" AND " +
		" s.M_Product_ID="+M_Product_ID+" AND " +
		" s.AD_Client_ID="+AD_Client_ID+
		"");
		if(isASIMandatory)
		{	
			//Ayesha  for reverse to consider M_AttributeSetInstanceTo_ID
			if(des != null && des.contains("{->"))
		
			{
				sql.append(
						" AND s.M_AttributeSetInstance_ID="+line.getM_AttributeSetInstanceTo_ID()+"" +
					    "");
			}else {
			//end
				sql.append(
						" AND s.M_AttributeSetInstance_ID="+line.getM_AttributeSetInstance_ID()+"" +
					    "");
			}
		}
		sql.append(				
				" GROUP BY s.M_Product_ID,p.Value,s.M_Locator_ID" +
					"");
		String avlQty_str="";
		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName()); ///get_TrxName() insteadof null
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					avlQty_str=rs.getString(4);
					BigDecimal avlQty=new BigDecimal(avlQty_str);
					if(avlQty.compareTo(line.getMovementQty())>=0)
					{
						isProductAvailable=true;
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		System.out.println("avlQty_str:"+avlQty_str+"isProductAvailable::"+isProductAvailable);
		return isProductAvailable;
	}

	public boolean isSOTrx(MMovementLine line) {
		return line.getMovementQty().signum() < 0;
	}
	
	//

	public static final String COLUMNNAME_M_Batch_ID = "M_Batch_ID";

	public void setM_Batch_ID(int M_Batch_ID) {
		if (M_Batch_ID < 1)
			set_Value(COLUMNNAME_M_Batch_ID, null);
		else
			set_Value(COLUMNNAME_M_Batch_ID, Integer.valueOf(M_Batch_ID));

	}

	public int getM_Batch_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_M_Batch_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 * @author Muntasim
	 * @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception {
		// Muntasim 20 May
		String isPeriodOpen = "";
		Timestamp DateTrx = getMovementDate();
		System.out.println("DateTrx::" + DateTrx);
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";

		}
		return isPeriodOpen;
	}

	public static final String COLUMNNAME_T_Requisition_ID = "T_Requisition_ID";

	// Driver info
	public static final String COLUMNNAME_DriverHelper = "DriverHelper";

	public static final String COLUMNNAME_MobileNumber = "MobileNumber";

	public static final String COLUMNNAME_Vehicle_Reg_No = "Vehicle_Reg_No";

	public static final String COLUMNNAME_Vehicle_Type = "Vehicle_Type";

	public static final String COLUMNNAME_VehicleCapacity = "VehicleCapacity";
	// end
	// 2024-07-07 added by shanzida
	/** Column name LoadUnLoad_BP_ID */
	public static final String COLUMNNAME_LoadUnLoad_BP_ID = "LoadUnLoad_BP_ID";

	public void setT_Requisition_ID(int T_Requisition_ID) {
		if (T_Requisition_ID < 1)
			set_Value(COLUMNNAME_T_Requisition_ID, null);
		else
			set_Value(COLUMNNAME_T_Requisition_ID, Integer.valueOf(T_Requisition_ID));

	}

	public int getT_Requisition_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_Requisition_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	// =====================
	public void setDriverHelper(String DriverHelper) {
		set_Value(COLUMNNAME_DriverHelper, DriverHelper);

	}

	public String getDriverHelper() {
		return (String) get_Value(COLUMNNAME_DriverHelper);
	}

	public void setMobileNumber(String MobileNumber) {
		set_Value(COLUMNNAME_MobileNumber, MobileNumber);

	}

	public String getMobileNumber() {
		return (String) get_Value(COLUMNNAME_MobileNumber);
	}

	public void setVehicle_Reg_No(String Vehicle_Reg_No) {
		set_Value(COLUMNNAME_Vehicle_Reg_No, Vehicle_Reg_No);

	}

	public String getVehicle_Reg_No() {
		return (String) get_Value(COLUMNNAME_Vehicle_Reg_No);
	}

	public void setVehicle_Type(String Vehicle_Type) {
		set_Value(COLUMNNAME_Vehicle_Type, Vehicle_Type);

	}

	public String getVehicle_Type() {
		return (String) get_Value(COLUMNNAME_Vehicle_Type);
	}

	public void setVehicleCapacity(String VehicleCapacity) {
		set_Value(COLUMNNAME_VehicleCapacity, VehicleCapacity);

	}

	public String getVehicleCapacity() {
		return (String) get_Value(COLUMNNAME_VehicleCapacity);
	}

	// end
	/**
	 * Set Business Partner .
	 * 
	 * @param LoadUnLoad_BP_ID Identifies a Business Partner
	 */
	// 2024-07-07 added by shanzida
	public void setLoadUnLoad_BP_ID(int LoadUnLoad_BP_ID) {
		if (LoadUnLoad_BP_ID < 1)
			set_Value(COLUMNNAME_LoadUnLoad_BP_ID, null);
		else
			set_Value(COLUMNNAME_LoadUnLoad_BP_ID, Integer.valueOf(LoadUnLoad_BP_ID));
	}

	/**
	 * Get Business Partner .
	 * 
	 * @return Identifies a Business Partner
	 */
	public int getLoadUnLoad_BP_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_LoadUnLoad_BP_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	
	public static final String COLUMNNAME_Ref_M_Movement_ID = "Ref_M_Movement_ID";
	public void setRef_M_Movement_ID(int Ref_M_Movement_ID) {
		if (Ref_M_Movement_ID < 1) 
			set_Value (COLUMNNAME_Ref_M_Movement_ID, null);
		else 
			set_Value (COLUMNNAME_Ref_M_Movement_ID, Integer.valueOf(Ref_M_Movement_ID));
		
	}

 	public int getRef_M_Movement_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_Ref_M_Movement_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}
