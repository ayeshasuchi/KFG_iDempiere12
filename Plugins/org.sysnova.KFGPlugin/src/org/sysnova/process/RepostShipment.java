package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.acct.Doc;
import org.compiere.acct.Doc_InOut;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.X_M_InOut;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *	Process Repost Shipment (Inter Company or Non Inter Company)
 *	
 *  @author Masud@Sysnova
 *  @date 27 Apr 11
 *  @version 1.1
 *  @Updated 19 Jun 2011 9:45 AM
 *  @Updated 19 Jan 2012 4:29 PM
 *  @Updated 27 Mar 2012 02:31 PM
 *  
 *  Updated by shyamal 0n 09-03-15: 
 *  Problem: when repost shipment with shipmentRepost process , at the time of update costdetail if condition check update (no==1).
 *  In the case of : one shipment line more than one costdetail entry for different attributesetinstance
 *  the costdetail update query return more than one .
 *  like no=2 ;(no==1) then repost not set to true.
 *  solve: now condition is (no>=1) 
 */   
              
public class RepostShipment extends SvrProcess       
{
	private BigDecimal	p_AD_Org_ID= new BigDecimal(0);
	private Timestamp	p_DateFrom = null;
	private Timestamp	p_DateTo = null;
	private Timestamp	m_MovementDate = null;
	private String 		p_DocNo = null;
	
	private String	    orderIdStr= "";
    private String	    productIdStr= "";
	private int			m_C_Bpartner_ID= 0;
	private String invdoc="";
	private int desireprice=0;
	/**	Invoice Lines			*/
	private String sql;
	ArrayList salessorderline =new ArrayList();
	Properties ctx = Env.getCtx();
	int AD_Client_ID=0;
	int m_AD_Org_ID = 0;
	int minoutID = 0;
	boolean status = false;
	int count = 0;
	String bp = "";
	
	ArrayList shipmentList=new ArrayList();
    ArrayList data=new ArrayList();
    String m_DateFrom = "";
    String m_DateTo = "";
    MInOut mInout = null;
    MInOutLine mInoutLine = null;
    
    Vector SO = new Vector();
    String message = "";
    String qryExtn = "";
    //PreparedStatement pstmt = null;	
	/**
	 *  Prepare - get Parameters.
	 */
	protected void prepare()  // 
	{  
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("bp"))
		        bp = (String)para[i].getParameter().toString();
			else if (name.equals("AD_Org_ID"))
				p_AD_Org_ID = ((BigDecimal)para[i].getParameter());
			else if (name.equals("dd1"))
				p_DateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("dd2"))
				p_DateTo = (Timestamp)para[i].getParameter();
			else if (name.equals("DocumentNo"))
				p_DocNo = (String)para[i].getParameter().toString();
			
		}
	  //  prepare
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		m_AD_Org_ID = p_AD_Org_ID.intValue();
		m_DateFrom = DB.TO_DATE(p_DateFrom);
		m_DateTo = DB.TO_DATE(p_DateTo);
		
		  
	}
	/**
	 * 	Process Batch
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{	
		String msg = ShipmentRepost();
		return msg;		
	}
	
	
	private String ShipmentRepost()
	{
        String SSO = "";
		shipmentList = getShipmentDoc();
		//this.commit();
		
		for (int i = 0; i < shipmentList.size(); i++)
		{
			Vector singleid=(Vector)shipmentList.get(i);
			minoutID = ((Integer)singleid.get(1));
			status = Update(minoutID);			
			if(status)
			  count++;
			  
			else 
			  {
				SO.add(singleid.get(1));
			  }
			
		}	
		String msg = "[ Shipment Reposted:"+count+ " ] ";
		for(int i=0;i<SO.size();i++)
		{
			SSO = SSO.concat((SO.get(i)).toString()).concat(",");
		}
		if(SSO.length() == 0)
		  SSO="0";
		
		
		return msg+"<BR><BR><font color='red'>"+" Shipment NotPosted:"+SSO+" "+"</font><BR><BR>";	
	}
	
	private boolean Update(int minoutID)
	{
		int productID = 0;
		BigDecimal currentCost=Env.ZERO;
		BigDecimal movementQty = Env.ZERO;
		BigDecimal newamt = Env.ZERO;
		String sql1 = "";
		boolean doRepost = false;
	
		                    
		
		mInout = new MInOut(Env.getCtx(),minoutID,get_TrxName());         
		if(mInout != null && minoutID>0) // Update Costdetail for Shippment only
		{
			MInOutLine[] mlines = mInout.getLines();
			m_MovementDate = mInout.getMovementDate();
			for(MInOutLine mline:mlines)
			{				
				if (mline.getM_Product_ID() >  0) 
				{
					productID = mline.getM_Product_ID();
					movementQty = mline.getMovementQty().abs();			
					//currentCost = getInterTransferPrice(productID);
					currentCost = getRepostProductPrice(productID,m_MovementDate,mline.getAD_Org_ID());
					if(currentCost.compareTo(Env.ZERO)== 0)
						continue;
					// newamt = movementQty.multiply(currentCost).negate(); //Updated by Masud@Sysnova.com 27-Mar-2012     
					if(currentCost.compareTo(Env.ZERO)== 1)
					{	
					sql1 = " UPDATE M_CostDetail "+
					       " set amt = "+currentCost+"*qty"+    
					       " where m_inoutline_id = "+mline.getM_InOutLine_ID()+" "   
					       ;
					int no = DB.executeUpdate(sql1,get_TrxName());
					
					///if(no==1)  //by shyamal on 09-03-15
					//added by shyamal on 09-03-15
					if(no>=1)
					 doRepost = true; // At-least one line updated 
					
					}
					
			     }			   
			}
			
		}	
		
		if(minoutID != 0 && doRepost)
		  {
			repostInOut(mInout);
			return true;
		  }	
		else 
			{
			  mInout = null; 
			  return false;		 	
			}
	}		
	
	private Doc_InOut getInOutDoc(X_M_InOut inOut)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(Env.getCtx(), getAD_Client_ID());
		Doc_InOut doc = (Doc_InOut) Doc.get(ass, X_M_InOut.Table_ID, inOut.getM_InOut_ID(), false, inOut.get_TrxName());
		return doc;
	}
	
	private String repostInOut(MInOut inOut)
	{
		if (inOut == null)
				return null;
		Doc_InOut doc = this.getInOutDoc(inOut);
		boolean force=false;
		boolean repost=true;
		String postStr=doc.post(force, repost);
		inOut = null;
		return postStr;
	}	//	repostInOut
//

	
	public ArrayList getShipmentDoc()
	{
		if(bp.equals("Inter Company"))
			qryExtn = " AND bp.ad_orgbp_id>0 ";
		else 
			qryExtn = " AND bp.ad_orgbp_id is null ";   
		
		if(p_DocNo == null)
		{	
			 sql = 
		    	  "SELECT  mout.m_inout_id,mout.documentno"+
		    	  " FROM"+
		    	  " M_InOut mout"+
		    	  " JOIN C_BPartner bp on (mout.c_bpartner_id = bp.c_bpartner_id)"+
		    	  " WHERE"+ 
		    	  " mout.issotrx='Y' "+
		    	  " AND mout.AD_Org_ID="+m_AD_Org_ID+" " +
		    	  " AND (mout.movementdate between "+m_DateFrom+" "+"AND "+ m_DateTo+" "+ ")"+
		    	  qryExtn+
		    	  "";	
		}
		else
		{
			 sql = 
		    	  "SELECT  mout.m_inout_id,mout.documentno"+
		    	  " FROM"+
		    	  " M_InOut mout"+
		    	  " JOIN C_BPartner bp on (mout.c_bpartner_id = bp.c_bpartner_id)"+
		    	  " WHERE"+ 
		    	  " mout.documentno='"+p_DocNo+"' AND issotrx='Y' "+                ///added by shyamal on 09-03-15: AND issotrx='Y' 
		    	  qryExtn+
		    	  "";	
		}
	     try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));       //  line0-Selection===================0
					line.add(rs.getInt(1));					
					data.add(line);
				}
			if(rs!=null) rs.close();
			if(pstmt!=null) pstmt.close();
		    }
		 catch (SQLException e)
		 {
			 System.out.println(e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		 }
		
			return data;
	}
	
	private BigDecimal getRepostProductPrice(int M_Product_ID, Timestamp MovementDate, int AD_Org_ID)
	{
		String yearStr=""+(MovementDate.getYear()+1900);
      	int year=Integer.parseInt(yearStr);
      	BigDecimal price = Env.ZERO;
      	PreparedStatement pstmt = null;
      	
      	String sql = 
      		       "SELECT PriceList FROM M_RepostProductPrice "+
      		       " WHERE AD_Org_ID=? AND M_Product_ID=? AND CalendarYear=?"+
      		       ""
      		       ;
      	try
			{
			pstmt = DB.prepareStatement (sql, get_TrxName());		
			pstmt.setInt(1, AD_Org_ID);
			pstmt.setInt(2, M_Product_ID);
			pstmt.setInt(3, year);
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				price = rs.getBigDecimal(1);
				break;					
			}
			if(rs!=null) rs.close ();
			if(pstmt!=null) pstmt.close ();
			}
		catch (Exception e)
		{
			System.out.println("sql Exception "+e.getMessage());
		}
      	
		return price;
	}
	
	
	
	
	//
	/*
	 * getInterTransferPrice
	 * @author Masud
	 * @date 09 Jan 11
	 */
	private BigDecimal getInterTransferPrice(int M_Product_ID)
	{
		BigDecimal unitprice=Env.ZERO;
		BigDecimal list_price=Env.ZERO;
		BigDecimal limit_price=Env.ZERO;
		//int m_pricelist_version_id=1001402;    //my pc
		int m_pricelist_version_id=1004245; // Transfer Pricelist Version   -   1004245 
		String sql = "SELECT "
			+ " pricelist,pricelimit"
			+ " FROM m_productprice "
			+ " WHERE " 
			+ " m_product_id='"+M_Product_ID+"' " 
			+ " AND AD_Client_ID="+1000000
			+ " AND m_pricelist_version_id="+m_pricelist_version_id;
		System.out.println(" sql"+sql);
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		try
		{
			pstmt = DB.prepareStatement (sql,  get_TrxName());
			rs= pstmt.executeQuery ();
			if (rs.next ())
			{
				list_price = rs.getBigDecimal(1);
				unitprice=list_price;
			}
			if(rs!=null) rs.close ();
			if(pstmt!=null) pstmt.close ();
		}
		catch (Exception e)
		{
			System.out.println("sql Exception "+e.getMessage());
		}
		return unitprice;
	}
	
		
}	
	