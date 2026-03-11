package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Vector;
import java.util.logging.Level;         
import org.compiere.model.MOrder;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.sysnova.model.MOrderExt;
import org.sysnova.model.X_T_SalesDiscount;

import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 * Process SalesDiscountProcess   
 * 
 * @author Masud @ Sysnova 
 * @date 12 February 12 
 * @updated 14 February 12 
 * @version 1.1    
 */      
public class SalesDiscountProcess extends SvrProcess {

	private String p_C_Order_Doc = "";
	private int p_AD_Org_ID;
	private Timestamp p_DateFrom;
	private Timestamp p_DateTo;

	private ArrayList<Integer> movementList = new ArrayList<Integer>();	
	private boolean doRepost = false; 
	private int count;
	private String sql;
	private PreparedStatement st;
	private ResultSet rs;
	private StringBuffer userList = new StringBuffer();
	private String users;
	private HashMap<Integer,Integer> userOrg = new HashMap<Integer,Integer>();
   
	@Override  
	protected void prepare() 
	{ 

		for (ProcessInfoParameter para : getParameter()) 
		{ 
			if (para.getParameter() == null)
				;
			else if (para.getParameterName().equals("AD_Org_ID")) {
				p_AD_Org_ID = ((BigDecimal) para.getParameter()).intValue();
			} else if (para.getParameterName().equals("DateFrom")) {
				p_DateFrom = (Timestamp) para.getParameter();
			} else if (para.getParameterName().equals("DateTo")) { 
				p_DateTo = (Timestamp) para.getParameter(); 
			}  
		} 
		deletePrevious();   
	}

	@Override
	protected String doIt() throws Exception 
	{		
		      
		sql =   "SELECT distinct u.ad_user_id,o.ad_org_id "         
			   +" FROM AD_User u "
			   +" JOIN AD_Org o ON (u.ad_org_id = o.ad_org_id) "
			   +" WHERE "
			   +" u.ad_client_id = 1000000 "
			   +" and (o.ad_org_id = '"+p_AD_Org_ID+"' or '"+p_AD_Org_ID+"'=0 ) "
			   +"";
		try
		{
			st = DB.prepareStatement(sql, get_TrxName());
			rs = st.executeQuery();
			while (rs.next())
			{ 
				userList.append(rs.getInt(1)).append(",");
				if(!userOrg.containsKey(rs.getInt(1))) {      
					userOrg.put(rs.getInt(1), rs.getInt(2));	
				}
				
				
			}	
		}  catch (SQLException e)
			 {
				 System.out.println(e.getMessage());
				 log.log(Level.SEVERE, sql.toString(), e);
			 } finally{
				 DB.close(rs, st);
				 rs = null;
				 st = null; 
			 }	 			 
		String users=userList.substring(0, userList.length()-1);   
		System.out.println(users);   
		
		sql =  "Select C_Order_ID FROM C_Order"
			  +" WHERE " 
			  +" docstatus = 'DR' "
			  +" AND issotrx = 'Y' "
			  +" AND ad_client_id=1000000 "
			  +" AND ad_org_id=1000093"
			  +" AND TRUNC(DateOrdered) between " +DB.TO_DATE(p_DateFrom)+ "AND " + DB.TO_DATE(p_DateTo)			  
			  +" AND  createdby in ("+users+")" 
			  +" Order by 1";     

			try   
			{
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					int C_Order_ID = rs.getInt("C_Order_ID");
					boolean status = processIt(C_Order_ID); 
				} 
			rs.close();
			pstmt.close();
		    }
			 catch (SQLException e)
			 {
				 System.out.println(e.getMessage());
				 log.log(Level.SEVERE, sql.toString(), e);
			 }   
		
			 
			 userList = null;
			 userOrg.clear();
			 userOrg = null;    
		return "";    
	}
	

	private boolean processIt(int C_Order_ID) 
	{ 
		
		MOrderExt order = new MOrderExt(getCtx(), C_Order_ID, get_TrxName());		 
		HashMap hm = order.KFGDiscounts();
		BigDecimal discount = Env.ZERO;
		int M_Product_ID = 0;
		String key = "";
		
		ArrayList<Vector> list = new ArrayList<Vector>(); 
		if(hm == null || hm.size() == 0)
			return false; 	
		Iterator iterator = hm.keySet().iterator();
		while (iterator.hasNext()) 
		{ 
			key = (String) iterator.next();
			M_Product_ID = Integer.parseInt(key);
			Vector v = (Vector) hm.get(key); 
			discount = new BigDecimal(v.get(6).toString()); 
			System.out.println("discount == "+v.get(6)); 
			Vector storeLine = new Vector();
			storeLine.add(M_Product_ID);
			storeLine.add(v.get(1));
			storeLine.add(discount);
			list.add(storeLine);			
		}
		for(Vector product:list)
		{
			 boolean ok = pesistData(order, product);
		}
	   
				 

		return false;
	}

	private boolean pesistData(MOrder order, Vector product) 
	{
		 BigDecimal discountAmt = new BigDecimal(product.get(2).toString());
		 
		 if(discountAmt.compareTo(Env.ZERO) == 0)
			 return false;    
		 
		 
		 X_T_SalesDiscount ob = new X_T_SalesDiscount(getCtx(), 0, get_TrxName());
		 ob.setAD_Org_ID(userOrg.get(order.getCreatedBy()));   
		 ob.setDocumentNo(order.getDocumentNo());  
		 ob.setDateOrdered(order.getDateOrdered());
		 ob.setC_BPartner_ID(order.getC_BPartner_ID());
		 ob.setGrandTotal(order.getGrandTotal());
		 ob.setM_Product_ID((Integer)product.get(0));
		 ob.setQty(new BigDecimal(product.get(1).toString())); 
		 ob.setDiscountAmt(discountAmt); 
		 ////
		 boolean isSave = ob.save();   
		 return isSave;   
	}

	private void deletePrevious() 
	{
		sql = "Delete From T_SalesDiscount where ad_org_id='"+p_AD_Org_ID+"' or '"+p_AD_Org_ID+"'=0 "+  
		      " and dateordered between " +DB.TO_DATE(p_DateFrom)+ "AND " + DB.TO_DATE(p_DateTo);    
		DB.executeUpdate(sql, null);        
		  
	}

		

}	