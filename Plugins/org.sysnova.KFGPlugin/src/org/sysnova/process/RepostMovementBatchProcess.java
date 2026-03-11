package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

import org.compiere.acct.Doc;
import org.compiere.acct.Doc_Movement;
import org.compiere.model.X_M_Movement;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.model.MMovement;  
import org.compiere.model.MMovementLine;
import org.compiere.model.MAcctSchema; 

import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 * Process RepostMovementBatchProcess  
 * 
 * @author Masud @ Sysnova
 * @date 02 February 12
 * @version 1.0 
 */
public class RepostMovementBatchProcess extends SvrProcess {

	private String p_M_Movement_ID = "";
	private int p_AD_Org_ID;
	private Timestamp p_DateFrom;
	private Timestamp p_DateTo;

	private ArrayList<Integer> movementList = new ArrayList<Integer>();
	private boolean doRepost = false; 
	private int count;
  
	@Override
	protected void prepare() {

		for (ProcessInfoParameter para : getParameter()) 
		{ 
			if (para.getParameter() == null)
				;
			else if (para.getParameterName().equals("M_Movement_ID")) {
				p_M_Movement_ID = ((String) para.getParameter());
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
		int M_Movement_ID = 0;
		int M_Product_ID = 0;
		BigDecimal MovementQty = Env.ZERO;
		int AD_Org_ID = 0;
		int year = 0;
		BigDecimal yearPrice = Env.ZERO;
		String sql = "";		
		movementList = getMovementDoc();
		this.commitEx();  
		MMovement mv; 
		
		
		for (Integer ID : movementList) 
		{
			mv = new MMovement(getCtx(), ID , null);  
			if (mv == null)
				return "Not a valid processed document!";
			
			if (mv.getM_Movement_ID() == 0) 
				return "Not a valid processed document!"; 
			
			Timestamp MovementDate = mv.getMovementDate();
			year = MovementDate.getYear() + 1900;				
			MMovementLine[] mMovementLines = mv.getLines(true);
			for (MMovementLine line : mMovementLines) 
			{
				if (line.getM_Product_ID() > 0) 
				{ 
					M_Product_ID = line.getM_Product_ID();
					MovementQty = line.getMovementQty();
					AD_Org_ID = line.getAD_Org_ID();
					yearPrice = getPriceListCost(M_Product_ID, AD_Org_ID, year+ "");
					
					if (yearPrice.compareTo(Env.ZERO) == 1)
					{

						sql = "UPDATE M_CostDetail " + " SET amt = " + yearPrice +"*qty"
								+ " WHERE M_MovementLine_ID = "
								+ line.getM_MovementLine_ID() + "";  
						System.out.println("updatesql:" + sql);
						int no = DB.executeUpdate(sql, null);
						System.out.println(no);   
						if(no > 0) {  
							 doRepost = true; // At-least one line updated  
						}			
						
					}										
				} // if there is product 
			} // End all lines of Header
			
			  if(ID != 0 && doRepost)
			   {
				 repostInOut(mv);    
				 count++; 
			   }		
			  
			  mv = null;
			  mMovementLines = null; 
			  doRepost = false;
		}	 

		long now2 = System.currentTimeMillis(); 
		movementList.clear();
		movementList = null;
		return "Reposted: " + count + "<BR><BR><BR> " + "Duration: "
				+ (now2 - now1) / 1000 + "Sec."; 
		
	}

	private String repostInOut(MMovement mv) 
	{
		if (mv.getM_Movement_ID() == 0)
			return null;  
		Doc_Movement doc = this.getMovementDoc(mv);
		boolean force = true;
		boolean repost = true;
		String postStr = doc.post(force, repost);
		mv = null;  
		return postStr;
	}
	
	private Doc_Movement getMovementDoc(MMovement mv) { 
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(),getAD_Client_ID());
		Doc_Movement doc = (Doc_Movement) Doc.get(ass,X_M_Movement.Table_ID, mv.getM_Movement_ID(), false,mv.get_TrxName());
		return doc; 
	}

	private ArrayList getMovementDoc() 
	{
		String qryExtn = "";
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList temp = new ArrayList(); 

		try {

			if (p_AD_Org_ID > 0) 
				qryExtn = " AND m.AD_Org_ID = " + p_AD_Org_ID;

			if(!p_M_Movement_ID.equals(""))
			{
				qryExtn=qryExtn+" AND m.M_Movement_ID in ("+p_M_Movement_ID+")";
			} 

			if (p_DateFrom != null && p_DateTo != null)
				qryExtn = qryExtn + " AND TRUNC(m.Movementdate) between " + DB.TO_DATE(p_DateFrom)+ "AND " + DB.TO_DATE(p_DateTo); 
			
            if(qryExtn.equals(""))  
            	return temp;   
			// Select the Processed Internal-use Document in-order to repost.
			sql = " SELECT distinct m.M_Movement_ID,m.processedon "
					+ " FROM "
					+ " M_Movement m "
					+ " WHERE "
					+ " m.processed ='Y' and m.posted='Y' and m.docstatus in  ('CO','CL','VO','RE') "
					+ qryExtn
					+ " order by m.processedon"; 

			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) 
			{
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
	 
	private BigDecimal getPriceListCost(int M_Product_ID, int AD_Org_ID,String year) 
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

			pstmt = DB.prepareStatement(sql, null); 
			rs = pstmt.executeQuery();
			while (rs.next()) {
				ob = rs.getObject(1);
			}
			if (ob == null)
				return Env.ZERO;
			listPrice = ((BigDecimal) ob).divide(Env.ONE, 4,
					BigDecimal.ROUND_HALF_DOWN);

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