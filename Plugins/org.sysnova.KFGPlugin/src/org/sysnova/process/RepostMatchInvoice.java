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
import org.compiere.model.MAcctSchema;
import org.compiere.model.MCost;
import org.compiere.model.MMatchInv;
import org.compiere.model.MProduct;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.model.X_M_MatchInv;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.acct.Doc_MatchInv;
/**
 *	Process Repost Match Invoice
 *	
 *  @author Masud@Sysnova
 *  @date 24 Aug 11
 *  @version 1.0
 *  @Updated 
 */
              
public class RepostMatchInvoice extends SvrProcess       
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
	int M_MatchInv_ID = 0;
	boolean status = false;
	int count = 0;
	String bp = "";
	
	ArrayList matchIvoiceDocList=new ArrayList();
    ArrayList data=new ArrayList();
    String m_DateFrom = "";
    String m_DateTo = "";
    
    Vector SO = new Vector();
    String message = "";
    String qryExtn = "";
    PreparedStatement pstmt = null;	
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
			else if (name.equals("AD_Org_ID"))
				p_AD_Org_ID = ((BigDecimal)para[i].getParameter());
			else if (name.equals("dd1"))
				p_DateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("dd2"))
				p_DateTo = (Timestamp)para[i].getParameter();		
			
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
		this.commitEx();
		
		String msg = MatchInvoiceRepost();
		return msg;		
	}
	
	
	private String MatchInvoiceRepost()
	{
        String SSO = "";
		matchIvoiceDocList = getMatchIvoiceDoc();
		
		for (int i = 0; i < matchIvoiceDocList.size(); i++)
		{
			Vector singleid=(Vector)matchIvoiceDocList.get(i);
			M_MatchInv_ID = ((Integer)singleid.get(1));
			status = Update(M_MatchInv_ID);			
			if(status)
			  count++;
			  
			else 
			  {
				SO.add(singleid.get(1));
			  }
			
		}	
		String msg = "[ Match Invoice Re-posted:"+count+ " ] ";
		for(int i=0;i<SO.size();i++)
		{
			SSO = SSO.concat((SO.get(i)).toString()).concat(",");
		}
		if(SSO.length() == 0)
		  SSO="0";
		
		
		return msg+"<BR><BR><font color='red'>"+" Match Invoice Not Re-Posted:"+SSO+" "+"</font><BR><BR>";	
	}
	
	private boolean Update(int M_MatchInv_ID)
	{
		String status = "";
		status = repostMatchInv(M_MatchInv_ID);
		if(status == null)
		 return true;
		else 
		  return false;
	}		
	
	

	private Doc_MatchInv getMatchInvDoc(X_M_MatchInv matchInv)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_MatchInv doc = (Doc_MatchInv) Doc.get(ass, X_M_MatchInv.Table_ID, matchInv.getM_MatchInv_ID(), false, matchInv.get_TrxName());
		return doc;
	}
	/**
	 * 	repost MatchInv
	 */
	private String repostMatchInv(int record_id)
	{
		if (record_id == 0)
				return null;
		MMatchInv matchInv=new MMatchInv(Env.getCtx(),record_id,null);
		Doc_MatchInv doc = this.getMatchInvDoc(matchInv);
		boolean force=false;
		boolean repost=true;
		String postStr=doc.post(force, repost);
		matchInv = null;
		return postStr;
	}	//	repostInOut

	
	public ArrayList getMatchIvoiceDoc()
	{
			 sql = 
		    	  "SELECT M_MatchInv_ID"+
		    	  " FROM"+
		    	  " M_MatchInv"+		    	 
		    	  " WHERE"+ 
		    	  " posted = 'Y' "+
		    	  " AND AD_Org_ID="+m_AD_Org_ID+" " +
		    	  " AND (datetrx between "+m_DateFrom+" "+"AND "+ m_DateTo+" "+ ")"+		    	  
		    	  "";			
	     try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));       //  line0-Selection===================0
					line.add(rs.getInt(1));					
					data.add(line);
				}
			rs.close();
			pstmt.close();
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
		rs.close ();
		pstmt.close ();
		pstmt = null;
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
		try
		{
			pstmt = DB.prepareStatement (sql, null);
			ResultSet rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				list_price = rs.getBigDecimal(1);
				unitprice=list_price;
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			System.out.println("sql Exception "+e.getMessage());
		}
		return unitprice;
	}
	
		
}	
	
