package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

import org.compiere.acct.Doc;
import org.compiere.acct.Doc_Inventory;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.X_M_Inventory;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

/** 
 * Process RepostInternaluseFrom_ProductionCostDetail
 * 
 * @author Masud @ Sysnova
 * @date 21 April 12
 * @version 1.0  
 *  
 */
public class RepostInternaluseFrom_Production extends SvrProcess {

	private int p_M_Inventory_ID;
	private int p_AD_Org_ID;
	private Timestamp p_DateFrom;
	private Timestamp p_DateTo;

	private int M_Inventory_ID;
	private ArrayList inventory = new ArrayList();

	@Override
	protected void prepare()   
	{

		for (ProcessInfoParameter para : getParameter()) 
		{   
			if (para.getParameter() == null)
				;
			else if (para.getParameterName().equals("M_Inventory_ID")) {
				p_M_Inventory_ID = ((BigDecimal) para.getParameter())
						.intValue();
			} else if (para.getParameterName().equals("AD_Org_ID")) {
				p_AD_Org_ID = ((BigDecimal) para.getParameter()).intValue();
			} else if (para.getParameterName().equals("DateFrom")) {
				p_DateFrom = (Timestamp) para.getParameter();
			} else if (para.getParameterName().equals("DateTo")) { 
				p_DateTo = (Timestamp) para.getParameter(); 
			}

		}

	}

	@Override
	protected String doIt() throws Exception 
	{ 

		long now1 = System.currentTimeMillis();
		String sql = "";
		String sql1 = "";
		int M_Product_ID = 0;
		BigDecimal MovementQty = Env.ZERO;
		int AD_Org_ID = 0;
		int year = 0;
		BigDecimal yearPrice = Env.ZERO;
		StringBuilder sb = null;
		BigDecimal newamt = Env.ZERO;

		inventory = getDocument();

		for (int i = 0; i < inventory.size(); i++) {
			// Start for a Document.
			M_Inventory_ID = (Integer) inventory.get(i);

			if (M_Inventory_ID == -1)
				return "Not a valid processed document!";

			MInventory inv = new MInventory(getCtx(), M_Inventory_ID, null); // New
																				// Object
																				// without
																				// BEGIN
			if (inv == null)
				return "Not a valid processed document!";

			Timestamp MovementDate = inv.getMovementDate();
			year = MovementDate.getYear() + 1900;
			MInventoryLine[] mInventoryLines = inv.getLines(true);
			for (MInventoryLine line : mInventoryLines) {

				if (line.getM_Product_ID() > 0) {
					M_Product_ID = line.getM_Product_ID(); 
					MovementQty = line.getMovementQty();
					AD_Org_ID = line.getAD_Org_ID();
				Integer	attributesetinstanceID=line.getM_AttributeSetInstance_ID();
					yearPrice = getPriceFromProductionCostDetail(M_Product_ID, AD_Org_ID,MovementDate,attributesetinstanceID);
					
//					yearPrice = getPriceListCost(M_Product_ID, AD_Org_ID, year
//							+ ""); 
					 
					//newamt = MovementQty.multiply(yearPrice);
					if (yearPrice.compareTo(Env.ZERO) == 1) {

						sql1 = "UPDATE M_CostDetail " + " SET amt = " + yearPrice +"*qty"
								+ " WHERE M_InventoryLine_ID = "
								+ line.getM_InventoryLine_ID() + "";  
						System.out.println("updatesql:" + sql1);
						int no = DB.executeUpdate(sql1, null);
						System.out.println(no);
						System.out.println(sql1);
					}
					System.out.println(M_Product_ID + "=" + yearPrice);
				}
			} // Line complete
			inv = null;
			mInventoryLines = null;
			// Document Update finish.
			// repost start();

			String msg = repostInventory(M_Inventory_ID);
			if (msg == null)
				msg = "Reposted: " + M_Inventory_ID;

			// repost end();

		}

		long now2 = System.currentTimeMillis();

		return "Reposted: " + inventory.size() + "<BR><BR><BR> " + "Duration: "
				+ (now2 - now1) / 1000 + "Sec.";
	}

	private ArrayList getDocument() 
	{      

		String qryExtn = "";
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList temp = new ArrayList(); 

		try {

			if (p_AD_Org_ID > 0) 
				qryExtn = " AND i.AD_Org_ID = " + p_AD_Org_ID;

			if (p_M_Inventory_ID > 0)
				qryExtn = qryExtn + " AND i.M_Inventory_ID = "
						+ p_M_Inventory_ID;

			if (p_DateFrom != null && p_DateTo != null)
				qryExtn = qryExtn + " AND TRUNC(i.Movementdate) between "
						+ DB.TO_DATE(p_DateFrom)+ "AND " + DB.TO_DATE(p_DateTo); 
			
            if(qryExtn.equals(""))  
            	return temp;  
			// Select the Processed Internal-use Document in-order to repost.
			sql = " SELECT distinct(i.M_Inventory_ID),i.processedon "
					+ " FROM "
					+ " M_Inventory i "
					+ " JOIN M_InventoryLine il on (i.m_inventory_id = il.m_inventory_id) "
					+ " WHERE "
					+ " i.processed='Y' AND i.posted='Y' AND i.docstatus in ('CO','CL','VO','RE') "
					+ " AND il.qtyinternaluse<>0 " + qryExtn
					+ " order by i.processedon"; 

			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				temp.add(rs.getInt(1));
			}

		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return temp;
	}

	/**
	 * repost Order
	 */
	private String repostInventory(int record_id) {
		if (record_id == 0)
			return null;
		MInventory inv = new MInventory(Env.getCtx(), record_id, null);
		Doc_Inventory doc = this.getInventoryDoc(inv);
		boolean force = true;
		boolean repost = true;
		String postStr = doc.post(force, repost);
		inv = null;
		return postStr;
	} // repostOrder

	private Doc_Inventory getInventoryDoc(X_M_Inventory inventory) {
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(),
				getAD_Client_ID());
		Doc_Inventory doc = (Doc_Inventory) Doc.get(ass,
				X_M_Inventory.Table_ID, inventory.getM_Inventory_ID(), false,
				inventory.get_TrxName());
		return doc;
	}

	private BigDecimal getPriceListCost(int M_Product_ID, int AD_Org_ID,
			String year) 
	{
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Object ob = null;
		BigDecimal listPrice = Env.ZERO;
		try {
			sql = " SELECT pricelist FROM m_repostproductprice " + " WHERE "
					+ " AD_Org_ID = " + AD_Org_ID 
					+ " AND m_product_id = '" + M_Product_ID + "' "
					+ " AND calendaryear = " + year 
					+ " AND AD_Client_ID = " + getAD_Client_ID()
					+ ""; 

			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				ob = rs.getObject(1);
			}
			if (ob == null)
				return Env.ZERO;
			listPrice = ((BigDecimal) ob).divide(Env.ONE, 4, BigDecimal.ROUND_HALF_DOWN);

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return listPrice;
	}
	
	private BigDecimal getPriceFromProductionCostDetail (int M_Product_ID, int AD_Org_ID,Timestamp date,int attributesetinstanceID) 
	{
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Object ob = null;
		BigDecimal listPrice = Env.ZERO;
		//  " Select  sum(cd.amt) as amt,sum(cd.qty) as qty,abs(sum(cd.amt)/sum(cd.qty)) as price "
		try  
		{
		String	sql = " Select  sum(abs(cd.amt))/sum(abs(cd.qty)) as price "  
					+ " FROM "    
					+ " M_Production mp "  
					+ " JOIN M_ProductionPlan plan on (mp.M_Production_id = plan.M_Production_id) "   
					+ " JOIN M_ProductionLine line on (plan.M_ProductionPlan_id = line.M_ProductionPlan_id) " 
					+ " JOIN M_CostDetail cd on (line.M_ProductionLine_id = cd.M_ProductionLine_id and line.m_attributesetinstance_id=cd.m_attributesetinstance_id) "
					+ " WHERE "
					+ " mp.ad_org_id = '"+AD_Org_ID+"' "
					//+ " AND mp.movementdate = '"+date+"' "
					+ " AND line.m_product_id = '"+M_Product_ID+"' "
					+ " AND line.m_attributesetinstance_id = "+attributesetinstanceID+" "
					
					//+ " AND line.movementqty<0 " 
					;  
		System.out.print(sql);
		
		pstmt = DB.prepareStatement(sql, get_TrxName());
		rs = pstmt.executeQuery();
			while (rs.next()) 
			{
				ob = rs.getObject(1);
			}
			if (ob == null)
				return Env.ZERO;
			
			listPrice = ((BigDecimal) ob); 
		
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}  
		 
		return listPrice;  
	}
	

}