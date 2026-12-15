package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MInventoryLineExt extends MInventoryLine {

	public MInventoryLineExt(Properties ctx, int M_InventoryLine_ID, String trxName) {
		super(ctx, M_InventoryLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInventoryLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {
		super.beforeSave(newRecord);
		//

		/// shyamal on 22-07-2020: when select project also select phase, task

		int project_id = 0, projectPhase_id = 0, projectTask_id = 0, projectLine_id = 0;

		Object project_id1 = get_Value("C_Project_ID");
		if (project_id1 != null)
			project_id = (int) project_id1;

		if (project_id > 0) // && (inventoryLine.getM_Product().getProductType().equals("S")))
		{
			Object projectPhase_id1 = get_Value("C_ProjectPhase_ID");
			if (projectPhase_id1 != null)
				projectPhase_id = (int) projectPhase_id1;

			if (projectPhase_id <= 0) {
				log.saveError("Select Project Phase", "");
				return false;
			}
			if (projectPhase_id > 0) {
				Object projectTask_id1 = get_Value("C_ProjectTask_ID");
				if (projectTask_id1 != null)
					projectTask_id = (int) projectTask_id1;
				if (projectTask_id <= 0) {
					log.saveError("Select Project Task", "");
					return false;
				}
			}
			if (projectTask_id > 0) {
				Object projectLine_id1 = get_Value("C_ProjectLine_ID");
				if (projectLine_id1 != null)
					projectLine_id = (int) projectLine_id1;

				if (projectLine_id <= 0) {
					log.saveError("Select Project Line", "");
					return false;
				}
			}
		}
		// end shyamal

		// Muntasim 30 May 09 InternalUse Inventory
		/// if(m_parent!=null)//Rifat Added for not posting QtyCount when processes.
		if ((!getM_Inventory().getDocAction().equals("VO")) && (getM_Inventory().getReversal_ID()) == 0
				&& !getM_Inventory().isProcessed())// updated by shyamal,shohorab.
			if (ifNotPossibleIntUse()) {
				log.saveError("Error", "Negative or zero quantity is not allowed for user.");
				return false;
			}

		// Muntasim 31 May 09
//		if (!isAdminKFG() && !isProductAvailable())
//		{
//			log.saveError("Error", "Insufficient Product Qty");
//			return false;
//		}

		// added by shyamal if repost then it will not check inventory for changing
		// charge
		// MInventory mi = new MInventory(getCtx(), getM_Inventory_ID(), get_TrxName());
		/*
		 * This is blocked by Shyamal, Shohorab on 27Apr2016. Inventory availability is
		 * always checked in MStorage at the time of document complete.
		 * if(!mi.isPosted()){ if (!isPhysicalInventoryAdjustmentRole() &&
		 * !isProductAvailable()) { log.saveError("Error", "Insufficient Product Qty");
		 * return false; } } //end shyamal
		 */

		// ##################### End: T20 ####################
		return true;

	}

	// ##################### Start: T20 ##################

	/**
	 * @param inventory newly added by shyamal it called from WInternalUse.java form
	 */
	public MInventoryLineExt(MInventory inventory) {
		this(inventory.getCtx(), 0, inventory.get_TrxName());
		setClientOrg(inventory);
		setM_Inventory_ID(inventory.getM_Inventory_ID());
		m_parent = inventory;
	} // MInOutLine

	/**
	 * ifNotPossibleIntUse
	 * 
	 * @author Muntasim
	 * @date 30 May 2009
	 * @return true/false
	 */
	public boolean ifNotPossibleIntUse() {
		boolean ifNotPossibleIntUse=false;
//		if(!isAdminKFG() && getQtyInternalUse().signum() <= 0)
//		{
//			ifNotPossibleIntUse=true;
//		}
		//27 April 11
		if(!isPhysicalInventoryAdjustmentRole() && getQtyInternalUse().signum() <= 0)
		{
		ifNotPossibleIntUse=true;
		}
		//==================by ayesha for cbf avg product 		
		if( (get_TrxName().contains("WCBFPreBatchClosingAdjustment") 
				|| get_TrxName().contains("WCBFConvertToKg"))
				&& getQtyInternalUse().signum() <= 0 ) {
			ifNotPossibleIntUse=false;
		}
		//==================by ayesha for cbf avg product 
		
		return ifNotPossibleIntUse;
	} //

	/**
	 * isProductAvailable
	 * 
	 * @author Muntasim
	 * @date 30 May 2009
	 * @return true/false
	 */
	public boolean isProductAvailable() {
		boolean isProductAvailable = false;

		boolean isASIMandatory = false;
		int M_Product_ID = getM_Product_ID();
		int M_Locator_ID = getM_Locator_ID();
		int AD_Org_ID = getAD_Org_ID();

		MProduct product = MProduct.get(getCtx(), M_Product_ID);
		if (product != null && product.isASIMandatory(isSOTrx())) {
			isASIMandatory = true;
		}
		// getM_AttributeSetInstance_ID()
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,p.Value," + // 1,2,3
				// -- Locator
				" s.M_Locator_ID, " + // 4
				// -- Storage
				" sum(s.QtyOnHand) AS QtyAvailable" + // 5
				// " FROM M_Storage s"+ //ayesha M_Stoarge to M_StorageOnHand
				" FROM M_StorageOnHand s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+
				// get data by organization and location
				" WHERE " + " s.AD_Org_ID=" + AD_Org_ID + " AND " + " s.M_Locator_ID=" + M_Locator_ID + " AND "
				+ " s.AD_Client_ID=" + AD_Client_ID + " AND " + " s.M_Product_ID=" + M_Product_ID + "" + "");
		if (isASIMandatory) {
			sql.append(" AND s.M_AttributeSetInstance_ID=" + getM_AttributeSetInstance_ID() + "" + "");
		}
		sql.append(" GROUP BY s.M_Product_ID,p.Value,s.M_Locator_ID" + "");
		String avlQty_str = "";
		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				avlQty_str = rs.getString(4);
				BigDecimal avlQty = new BigDecimal(avlQty_str);
				if (avlQty.compareTo(getQtyInternalUse()) >= 0) {
					isProductAvailable = true;
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		System.out.println("avlQty_str:" + avlQty_str + "isProductAvailable::" + isProductAvailable);
		return isProductAvailable;
	}

	/**
	 * ifAdminKFG
	 * 
	 * @author Muntasim
	 * @date 31 May 2009
	 * @return true/false
	 */
//	public boolean isAdminKFG()
//	{
//		boolean isAdminKFG=false;
//		int AD_User_ID=Env.getAD_User_ID(Env.getCtx());
//		MUser mUser=new MUser(Env.getCtx(),AD_User_ID,get_TrxName());
//		String userName=mUser.getNameOfUser(AD_User_ID);
//		if(userName!=null && userName.equals("AdminKFG"))
//		{
//			isAdminKFG=true;
//		}
//		return isAdminKFG;
//	}	//	

//kfg-kfi diferent	
	public boolean isPhysicalInventoryAdjustmentRole() {
		boolean isPhysicalInventoryAdjustment=false;
		int AD_Role_ID=Env.getAD_Role_ID(getCtx());
		MRole mRole=new MRole(getCtx(),AD_Role_ID,get_TrxName());
		String roleName=mRole.getName();
		String TrxName=get_TrxName();
		/*
		 * Blocked for access from different server and different user
		 * 20-04-2014-Rifat
		 * 
		if(AD_Role_ID == 1000014)
		{
			System.out.println("Role:Physical Inventory Adjustment");
			isPhysicalInventoryAdjustment=true;
		}
		*/
	//	if(roleName.startsWith("Physical Inventory Adjustment") || TrxName.contains("EPDataApproval")) // by ayesha
		if((roleName != null && roleName.startsWith("Physical Inventory Adjustment"))
                || TrxName.contains("EPDataApproval")
                || TrxName.contains("CBFProduction"))
		{
			isPhysicalInventoryAdjustment=true;
		}
		return isPhysicalInventoryAdjustment;
	} //

	// ##################### End: T20 ####################
	
	public static final String COLUMNNAME_MP_OT_Resource_ID = "MP_OT_Resource_ID";
	/*
	 * by ayesha@29sept2024@for report
	 */
	public void setMP_OT_Resource_ID(int MP_OT_Resource_ID) {
		if (MP_OT_Resource_ID < 1)
			set_ValueNoCheck(COLUMNNAME_MP_OT_Resource_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_MP_OT_Resource_ID,Integer.valueOf(MP_OT_Resource_ID));
	}

	/**
	 * Get MP_OT_Resource.
	 * 
	 * @return MP_OT_Resource
	 */
	public int getMP_OT_Resource_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_MP_OT_Resource_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
}
