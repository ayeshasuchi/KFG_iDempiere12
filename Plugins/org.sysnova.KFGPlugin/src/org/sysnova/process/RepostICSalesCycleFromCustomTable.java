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
import org.compiere.acct.Doc_Invoice;
import org.compiere.acct.Doc_Order;
import org.sysnova.model.C_KFG_org_parameters;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MCost;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MMatchInv;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.X_C_Invoice;
import org.compiere.model.X_C_Order;
import org.compiere.model.X_M_InOut;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;

/**
 *	Process Repost Inter Company Sales Cycle From Custom Table
 *	
 *  @author Masud@ Sysnova
 *  @date 11 Aug 2011
 *  @version 1.0
 *  @Updated 14 Aug 2011
 *  @Updated 21 Aug 2011 
 *  @Updated 23 Aug 2011
 *  
 */
              
public class RepostICSalesCycleFromCustomTable extends SvrProcess       
{
	private BigDecimal	p_AD_Org_ID= new BigDecimal(0);
	private BigDecimal	p_M_Product_ID= new BigDecimal(0);
	private String	p_C_Order_ID = "";
	private Timestamp	DateFrom = null;
	private Timestamp	DateTo = null;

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
	int m_M_Product_ID = 0;
    ///
	ArrayList sorderList=new ArrayList();
    ArrayList data=new ArrayList();
    MOrder mOrder=null;
    MOrder mSOrder=null;
    MOrder mPOrder=null;
    MOrderLine mOrderLine=null;
    String m_DateFrom = "";
    String m_DateTo = "";
    private Timestamp	p_DateFrom = null;
	private Timestamp	p_DateTo = null;
    MInvoice mInvoice = null;
    MInvoiceLine mInvoiceLine = null;
    MInOut mInout = null;
    MInOutLine mInoutLine = null;
    
    Vector SO = new Vector();
    Vector SHIP = new Vector();
    Vector INVCUS = new Vector();
    Vector PO = new Vector();
    Vector MR = new Vector();
    Vector INVVEN = new Vector();
    String message = "";
    int AD_Org_ID = 0;
	int SalesCount = 0;
	int POCount = 0;
	int countShip = 0;
	int countMR = 0;
	int customerCount = 0;
	int vendorCount = 0;
	//Trx trx = null;
	String trxName  ="SalesCycle";
	String msg= "";
        	
	/**
	 *  Prepare - get Parameters.
	 */
	protected void prepare()
	{  
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("AD_Org_ID"))
				p_AD_Org_ID = ((BigDecimal)para[i].getParameter());
			else if (name.equals("M_Product_ID"))
				p_M_Product_ID = ((BigDecimal)para[i].getParameter());
			else if (name.equals("dd1"))
				DateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("dd2"))
				DateTo = (Timestamp)para[i].getParameter();
			else if (name.equals("C_Order_ID"))
				p_C_Order_ID = (String)para[i].getParameter();
		}
	  		
		m_AD_Org_ID = p_AD_Org_ID.intValue();
		m_M_Product_ID = p_M_Product_ID.intValue();
		if(DateFrom!=null)
	 	 m_DateFrom = DB.TO_DATE(DateFrom);
		if(DateTo!=null)
		 m_DateTo = DB.TO_DATE(DateTo);
	}
	/**
	 * 	Process Batch
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{			
		         this.commitEx();   
		         System.gc();
		         
	    		 sorderList = getICSalesOrderReference();		
	   	    	 msg = doRepost();
	   	    	 return msg;
	}
	 
//	protected void finalize() throws Throwable
//	{
//		String msg = SalesRepost();
//		String msg1 = PurchaseRepost();
//		message = msg+msg1;
//		
//	}
	
	private String doRepost()
	{
		int countSO = 0,countSP = 0,countIN=0;String SSO="";String SSHIP="";String SINVCUS="";
		  
		countSO	= repostOrder();  
		countIN = repostInvoice();		
		countSP = repostInOut(); 
		
		String msg = "[ SO Reposted:"+SalesCount+" ;PO Reposted:"+POCount+"<BR>"+
		             "Shippment Reposted:"+countShip+" ;MR Reposted:"+countMR+"<BR>"+
		             "Invoice(Cus) Reposted:"+customerCount+" :Invoice(Ven) Reposted:"+vendorCount+" ] ";
//		for(int i=0;i<SO.size();i++)
//		{
//			SSO = SSO.concat((SO.get(i)).toString()).concat(",");
//		}
//		for(int i=0;i<SHIP.size();i++)
//		{
//			SSHIP = SSHIP.concat((SHIP.get(i)).toString()).concat(",");
//		}
//		for(int i=0;i<INVCUS.size();i++)
//		{
//			SINVCUS = SINVCUS.concat((INVCUS.get(i)).toString()).concat(",");
//		}
//		if(SSO.length() == 0){SSO="0";}if(SSHIP.length() == 0){SSHIP="0";}if(SINVCUS.length() == 0){SINVCUS="0";}
//		return msg+"<BR><font color='red'>"+" SO NotPosted:"+SSO+" "+"\n"+" SHIP NotPosted:"+SSHIP+" "+"\n"+
//		       " InvCus NotPosted:"+SINVCUS+" "+"</font><BR><BR>";
		return msg;
	}

	
	public int repostOrder() 
	{  
		boolean salesst = false;
		int C_Order_ID = 0;
	    int C_POrder_ID = 0;
		
		for (int i = 0; i < sorderList.size(); i++)
		{
			Vector singleOrder=(Vector)sorderList.get(i);
			C_Order_ID = ((Integer)singleOrder.get(1));
			C_POrder_ID = ((Integer)singleOrder.get(2));
					
			salesst = UpdateOrder(C_Order_ID , 'Y');
			if(salesst == true)
				SalesCount++;
			else 
				 SO.add(singleOrder.get(1));
			
			salesst = UpdateOrder(C_POrder_ID , 'N');
			if(salesst == true)
				POCount++;
			else {
				PO.add(singleOrder.get(2));
			}		
			
		}
		return SalesCount+POCount;
	}
	private int repostInOut()
	{

		int C_Order_ID = 0;
		int C_POrder_ID = 0;
		
		boolean shipst = false;
		for (int i = 0; i < sorderList.size(); i++)
		{
			Vector singleOrder=(Vector)sorderList.get(i);
			C_Order_ID = ((Integer)singleOrder.get(1));
			C_POrder_ID = ((Integer)singleOrder.get(2));
			
			shipst = UpdateShippment(C_Order_ID,'Y');
			if(shipst==true)
				countShip++;
			
			shipst = UpdateShippment(C_POrder_ID,'N'); 
			if(shipst==true)
				countMR++;
			 
			
		}
		
		return countShip+countMR;
	}
	private int repostInvoice()
	{

		int C_Order_ID = 0;
		int C_POrder_ID = 0;
	 	boolean inv = false;
		for (int i = 0; i < sorderList.size(); i++)
		{
			Vector singleOrder=(Vector)sorderList.get(i);
			C_Order_ID = ((Integer)singleOrder.get(1));
			C_POrder_ID = ((Integer)singleOrder.get(2));
			
			inv = UpdateInvoice(C_Order_ID , 'Y');
			if(inv == true)
				customerCount++;
			
			inv = UpdateInvoice(C_POrder_ID , 'N');
			if(inv == true)
				vendorCount++;
			
		} 
		
		return customerCount+vendorCount;
	}	
	private boolean UpdateOrder(int C_Order_ID, char isSoTrx)
	{
		BigDecimal currentCost=Env.ZERO;		
		String sql1 = "";
		BigDecimal sum = Env.ZERO;	
		String docStatus = "";
		BigDecimal QtyOrdered = Env.ZERO;
		int OrderLineID = 0; 
	    
		mOrder=new MOrder(Env.getCtx(), C_Order_ID , null);
		docStatus = mOrder.getDocStatus();
		
	    if(isSoTrx == 'Y'){
	    	setAD_Org_ID(mOrder.getAD_Org_ID()); 
	    }
	      
	    
		if((mOrder != null) && (docStatus.equals("CO") || docStatus.equals("CL") || docStatus.equals("DR") || docStatus.equals("IP")))
		{
			MOrderLine[] lines = mOrder.getLines();
			for(MOrderLine line:lines)
			{				
			    if (line.getM_Product_ID() >  0) 
				{				
			    currentCost = getRepostProductPrice(line.getM_Product_ID(),mOrder.getDateOrdered(),
					        this.AD_Org_ID,"trns");

			    if(currentCost==null || currentCost.compareTo(Env.ZERO)== 0)
					currentCost = line.getPriceActual();
			    QtyOrdered = line.getQtyOrdered();
			    OrderLineID = line.getC_OrderLine_ID();
			    sql1 = " UPDATE C_OrderLine set priceentered = "+currentCost+" "+
		           " ,priceactual = "+currentCost+" "+
		           " ,pricelist = "+currentCost+" "+
		           " ,linenetamt = ("+currentCost+"*"+QtyOrdered+")" +
		           " WHERE C_OrderLine_ID = "+OrderLineID+" "+
		           "";	    
			    int no = DB.executeUpdate(sql1,null);		   			   
				sum = sum.add(currentCost.multiply(QtyOrdered));  	
			    }	
			}
		     System.out.println(sum);
		     lines = null;
		     
		     sql1 = " UPDATE C_Order set totallines = "+sum+" "+
	         " ,grandtotal = " +sum+" "+ 
	         " WHERE C_Order_ID = "+C_Order_ID+" "+
	         "";	    
		     
 	         int no = DB.executeUpdate(sql1,null);
 	         mOrder = null;
 	         if(no == 1) 
 	        	 return true; 
 	         else 
 	        	 return false; 	         
		}
		else {
			  mOrder = null; return false; 
		}
		
	}	
	private void setAD_Org_ID(int AD_Org_ID) {
		// TODO Auto-generated method stub
		this.AD_Org_ID = AD_Org_ID;
	}
	
	private boolean  UpdateShippment(int C_Order_ID , char isSoTrx)
	{
		BigDecimal currentCost=Env.ZERO; 
		BigDecimal movementQty = Env.ZERO;
		BigDecimal TotalQty = Env.ZERO;  
		String sql1 = ""; 
		int M_InOut_ID = 0;		
		
		sql1 = "SELECT M_InOut_ID FROM M_InOut WHERE C_Order_ID = ?"+
		       " AND posted = 'Y'"+
		       " AND (docstatus in ('CO','CL','RE','VO'))"+
		       " AND issotrx = '"+isSoTrx+"'"+
		       "";      		
	   try{
			PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null); 
			pstmt.setInt(1, C_Order_ID );
			ResultSet rs = pstmt.executeQuery(); 
			while (rs.next())
			{
			   M_InOut_ID = rs.getInt(1); 
			
			   mInout = new MInOut(Env.getCtx(),M_InOut_ID,null);
		 	   if(M_InOut_ID !=0) // Update Cost-detail for Shipment only
		 	   { 
				 MInOutLine[] mlines = mInout.getLines(); 
				 for(MInOutLine mline:mlines)
				 { 				
					if (mline.getM_Product_ID() >  0) 
					{
					movementQty = mline.getMovementQty().abs();			
					currentCost = getRepostProductPrice(mline.getM_Product_ID(),mInout.getMovementDate()
							,mline.getAD_Org_ID(),""); // Take Shipment Price(PriceActual)
					if(currentCost==null || movementQty.compareTo(Env.ZERO)==0 ||currentCost.compareTo(Env.ZERO)== 0)
						continue;  
					TotalQty = TotalQty.add(movementQty);
					sql1 = " UPDATE M_CostDetail "+
					       " set amt = "+currentCost+"*qty"+    
					       " where m_inoutline_id = "+mline.getM_InOutLine_ID()+" "
					       ;
					int no = DB.executeUpdate(sql1,null);
					System.out.println(no);
					 
				    }			   
				  }	// For-each inOutLine		
			    } // Update Cost-detail for Shipment
		 	    // Repost - Doc
		 	    if(TotalQty.compareTo(Env.ZERO)!=0 && M_InOut_ID != 0){ 
		 			repostInOut(M_InOut_ID);     		 
		 		  } 
		 	    mInout = null;
		 	    TotalQty = Env.ZERO;
		    } //For-each inOut		
		   rs.close();
		   pstmt.close();
		   pstmt = null;
		   mInout = null;
		 }catch (SQLException e) 
		  {			
			System.out.println(e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);			
		  } 
		 return true;
	}	
	//
   private boolean UpdateInvoice(int C_Order_ID , char isSoTrx) 
   {
		int InvoiceID = 0;
		int InvoiceLineID = 0;
		BigDecimal currentCost=Env.ZERO;
		BigDecimal newamt = Env.ZERO;
		String sql1 = "";
		String sql2 = "";
		BigDecimal sum = Env.ZERO;	
		String docStatus = "";
		BigDecimal QtyInvoiced = Env.ZERO;
		
		sql1 = "SELECT C_Invoice_ID FROM C_Invoice WHERE C_Order_ID =?"+
		       " AND issotrx = '"+isSoTrx+"'"+
	           "";
		       	
	   try{
		  PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
		  pstmt.setInt(1, C_Order_ID);
		  ResultSet rs = pstmt.executeQuery();
		  while (rs.next())
		  {    
			InvoiceID = rs.getInt(1); 
			
			mInvoice=new MInvoice(Env.getCtx(), InvoiceID , null);
			docStatus = mInvoice.getDocStatus();
		    if(isSoTrx == 'Y')
		    	setAD_Org_ID(mInvoice.getAD_Org_ID());
		
		
		  if(mInvoice != null)  
		   { 
			MInvoiceLine[] lines = mInvoice.getLines();     
			for(MInvoiceLine line:lines) 
			{				
				if (line.getM_Product_ID() >  0)  
				{
			    currentCost = getRepostProductPrice(line.getM_Product_ID(),mInvoice.getDateInvoiced(),
			    		this.AD_Org_ID ,"trns");		
			    if(currentCost==null || currentCost.compareTo(Env.ZERO)== 0)
					currentCost = line.getPriceActual(); 
			    QtyInvoiced = line.getQtyInvoiced();	 
			    InvoiceLineID = line.getC_InvoiceLine_ID(); 
			    if(QtyInvoiced.compareTo(Env.ZERO) !=0) 
			    {  // Qty > 0 checking  
			    sql1 = " UPDATE C_InvoiceLine set priceentered = "+currentCost+" "+
		           " ,priceactual = "+currentCost+" "+
		           " ,pricelist = "+currentCost+" "+
		           " ,linenetamt = ("+currentCost+"*"+QtyInvoiced+")" +
		           " ,linetotalamt = ("+currentCost+"*"+QtyInvoiced+")" +
		           " WHERE C_InvoiceLine_ID = "+InvoiceLineID+" "+
		           "";	    
		        int no = DB.executeUpdate(sql1,null);	
		        newamt = QtyInvoiced.multiply(currentCost);
				sum = sum.add(newamt);    
				
				// Update M_CostDetial in-case of Purchase Invoices	
					if(mInvoice.isSOTrx() == false)
					{    						
						sql2 = " UPDATE M_CostDetail "+
						   " set amt = "+currentCost+"*qty"+ 
					       " where C_InvoiceLine_ID = "+InvoiceLineID+" "
					       ;
					    int no1 = DB.executeUpdate(sql2,null);
					    System.out.println(no1);
				    }
			     }	 // Qty checking end
			    } // For-Each Line
			}
		    System.out.println(sum);
		    lines = null;		    
		    if(sum.compareTo(Env.ZERO) != 0)
		     {
		     sql1 = " UPDATE C_Invoice set totallines = "+sum+" "+
	         " ,grandtotal = " +sum+" "+ 
	         " WHERE C_Invoice_ID = "+InvoiceID+" "+
	         "";	    
	         int no = DB.executeUpdate(sql1,null);
	         mInvoice = null;    
	         sum = Env.ZERO;   
	         if(no == 1 && ((docStatus.equals("CO")) || (docStatus.equals("CL")) || (docStatus.equals("RE")) || (docStatus.equals("VO")) )){
	        	 repostInvoice(InvoiceID);        	
			     } 
	         else{
	        	   if(isSoTrx=='Y')
	        		   INVCUS.add((Object)InvoiceID);
	        	   else 
	        		   INVVEN.add((Object)InvoiceID);
	          }    	         
		    } // Qty checking end
		    else{
		    	mInvoice = null;    
		        sum = Env.ZERO;  
		    }
		   } // For-each invoice   
			else {
				 mInvoice = null;
				 sum = Env.ZERO;
			 }
		  } // End-of While-Loop
		  rs.close();
		  pstmt.close();	
		  pstmt = null;
		   }catch (SQLException e){
			System.out.println(e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		 }	
		return true;
   }
   //////////////PO START
   
	private String doPurchaseRepost()
	{
		int countPO = 0,countMR = 0,countIN=0;
		String SPO="";String SMR="";String SINVVEN="";
		countPO	= PurchaseOrder();		
		countIN = InvoiceVendor();
		countMR = MaterialReceipt();
		String msg = "** [ PO Reposted:"+countPO+
		             "\nMR Reposted:"+countMR+
		             "\nInvoice(Ven) Reposted:"+countIN+" ] ";
		for(int i=0;i<PO.size();i++)
		{
			SPO = SPO.concat((PO.get(i)).toString()).concat(",");
		}
		for(int i=0;i<MR.size();i++)
		{
			SMR = SMR.concat((MR.get(i)).toString()).concat(",");
		}
		for(int i=0;i<INVVEN.size();i++)
		{
			SINVVEN = SINVVEN.concat((INVVEN.get(i)).toString()).concat(",");
		}
		if(SPO.length() == 0){SPO="0";}if(SMR.length() == 0){SMR="0";}if(SINVVEN.length() == 0){SINVVEN="0";}
		return msg+"<BR><font color='red'>"+" PO NotPosted:"+SPO+" "+"\n"+" MR NotPosted:"+SMR+" "+"\n"+
		       " InvVen NotPosted:"+SINVVEN+" "+"</font>"; 
		
	}
   
   private int PurchaseOrder()
   {
	    int count = 0;
	    int C_Order_ID = 0;
	    int C_POrder_ID = 0;
		boolean purchasest = false;
		for (int i = 0; i < sorderList.size(); i++)
		{
			Vector singleorder=(Vector)sorderList.get(i);
			C_Order_ID = ((Integer)singleorder.get(1));
			C_POrder_ID = ((Integer)singleorder.get(2));
			purchasest = UpdateOrder(C_Order_ID ,'N');
			if(purchasest == true)
			  {count++;
			  }
			else {PO.add(singleorder.get(2));}
			
		}
		return count;
   }
   private int MaterialReceipt()
   {
	   int count = 0;
		int OrderID = 0;
		boolean MRst = false;
		for (int i = 0; i < sorderList.size(); i++)
		{
			Vector singleorder=(Vector)sorderList.get(i);
			OrderID = ((Integer)singleorder.get(2));
			MRst = UpdateShippment(OrderID, 'N');
			if(MRst==true)
			 {count++;			  
			 }
			
		}
		
		return count;
   }
   private int InvoiceVendor()
   {
	    int count = 0;
		int OrderID = 0;
	 	boolean inv = false;
		for (int i = 0; i < sorderList.size(); i++)
		{
			Vector singleorder=(Vector)sorderList.get(i);
			OrderID = ((Integer)singleorder.get(2));
			inv = UpdateInvoice(OrderID, 'N');
			if(inv == true)
			 count++;
		} 
		
		return count;
   }

	private Doc_InOut getInOutDoc(X_M_InOut inOut)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_InOut doc = (Doc_InOut) Doc.get(ass, X_M_InOut.Table_ID, inOut.getM_InOut_ID(), false, inOut.get_TableName());
		return doc;
	}
	
	private String repostInOut(int record_id)
	{
		if (record_id == 0)
				return null;
		MInOut inOut=new MInOut(Env.getCtx(),record_id,null);
		Doc_InOut doc = this.getInOutDoc(inOut);
		boolean force=false;
		boolean repost=true;
		String postStr=doc.post(force, repost);
		inOut = null;
		return postStr;
	}	//	repostInOut
//
	private Doc_Invoice getInvoiceDoc(X_C_Invoice invoice)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_Invoice doc = (Doc_Invoice) Doc.get(ass, X_C_Invoice.Table_ID, invoice.getC_Invoice_ID(), false, invoice.get_TrxName());
		return doc;
	}
	
	/**
	 * 	repost invoice
	 */
	private String repostInvoice(int record_id)
	{
		if (record_id == 0)
				return null;
		//MInvoice invoice=new MInvoice(Env.getCtx(),record_id,null);
		MInvoice invoice=new MInvoice(Env.getCtx(),record_id,null);
		Doc_Invoice doc = this.getInvoiceDoc(invoice);
		boolean force=false;
		boolean repost=true;
		String postStr=doc.post(force, repost);
		invoice = null;
		return postStr;
	}	//	repostInvoice
	
	public ArrayList getICSalesOrderReference()
	{
		String qryExtn="";
		
		if(m_M_Product_ID>0)
		{
			qryExtn=qryExtn+" AND col.M_Product_ID="+m_M_Product_ID;
		}
		if(m_AD_Org_ID>0)
		{
			qryExtn=qryExtn+" AND sorder.AD_Org_ID="+m_AD_Org_ID;
		}
		
		if(!m_DateFrom.equals(""))
		{
			qryExtn=qryExtn+" AND TRUNC(sorder.dateordered)>="+m_DateFrom;
		}
		if(!m_DateTo.equals(""))
		{
			qryExtn=qryExtn+" AND TRUNC(sorder.dateordered)<="+m_DateTo;
		}
		
		if(p_C_Order_ID!=null && p_C_Order_ID.length()>0)
		{
			qryExtn=qryExtn+" AND sorder.C_Order_ID in ( "+p_C_Order_ID+" )";
		}
		
		 sql = 
	    	  "SELECT distinct sorder.c_order_id as orderid,sorder.ref_order_id as reference"+
	    	  " FROM"+
	    	  " C_Order sorder"+
	    	  " JOIN C_OrderLine col on(sorder.c_order_id = col.c_order_id)"+
	    	  " JOIN C_Bpartner bp on(sorder.c_bpartner_id = bp.c_bpartner_id)"+
	    	  " WHERE"+ 
	    	  " (sorder.docstatus in ('CO','CL','DR'))"+
	    	  " AND bp.ad_orgbp_id>0"+
	    	  " AND sorder.issotrx = 'Y'"+
	    	  " " +qryExtn + 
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
					line.add(rs.getInt(2));
					data.add(line);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
		 }
		 catch (SQLException e)
		 {
			 System.out.println(e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		 }
		
			return data;
	}
	
	/*
	 * 21 Nov 2010
	 * priceCalculation
	 * Calculate current price of a product
	 */
	public BigDecimal priceCalculation(int M_Product_ID,int M_AttributeSetInstance_ID,int org)
	{
		BigDecimal totalPrice=Env.ZERO;
		BigDecimal productCost=Env.ZERO;
		productCost=getProductCost(M_Product_ID,M_AttributeSetInstance_ID,org);
		C_KFG_org_parameters cKFG_org_parameters=new C_KFG_org_parameters(ctx, null,null);
		BigDecimal orgMarkup=cKFG_org_parameters.getOrg_markup(org, AD_Client_ID);
		BigDecimal percentedVal=Env.ZERO;
		if(orgMarkup !=null)
		{
			percentedVal=getPercentValue(productCost,orgMarkup);
			if(percentedVal !=null)
			{
				totalPrice=productCost.add(percentedVal);
			}
			else
			{
				totalPrice=productCost;
			}
		}
		else
		{
			totalPrice=productCost;
		}
		return totalPrice;
	}
	
	public BigDecimal getProductCost(int M_Product_ID,int M_AttributeSetInstance_ID,int org)
	{
		BigDecimal currentCost=Env.ZERO;
		MProduct product=new MProduct(ctx,M_Product_ID,null);
		String C_AcctSchema_ID_str =Msg.translate(Env.getCtx(), "$C_AcctSchema_ID");
		int C_AcctSchema_ID=Integer.parseInt(C_AcctSchema_ID_str);
		MAcctSchema as =new MAcctSchema(ctx,C_AcctSchema_ID,null);
		String costingMethod=null;
		boolean zeroCostsOK=true;
		MCost mCost=new MCost(ctx,0,null);
		currentCost=mCost.getCurrentCost (product,M_AttributeSetInstance_ID,as, org, costingMethod,Env.ONE, 0,zeroCostsOK, null,"",0);
		return currentCost;
	}

	
	public BigDecimal getPercentValue(BigDecimal value,BigDecimal percent)
	{
		BigDecimal percentedVal=Env.ZERO;
		BigDecimal onehundred = new BigDecimal(100);

		BigDecimal multiplier=Env.ZERO;
		if(value.compareTo(Env.ZERO)>0)
		{	
			multiplier=percent;
			multiplier = multiplier.divide(onehundred, 6, BigDecimal.ROUND_HALF_DOWN);
		}
		percentedVal= multiplier.multiply(value);
		percentedVal=percentedVal.divide(Env.ONE, 2, BigDecimal.ROUND_HALF_UP);
		return percentedVal;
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
	
	
	
	private BigDecimal getRepostProductPrice(int M_Product_ID, Timestamp DocumentDate, 
			int AD_Org_ID, String Type)
	{//trns
		PreparedStatement pstmt = null;
		String yearStr=""+(DocumentDate.getYear()+1900);
      	int year=Integer.parseInt(yearStr);
      	BigDecimal ShipmentPrice = Env.ZERO ,InvoicePrice = Env.ZERO;
		
      	String sql = 
      		       "SELECT PriceList,InvoicePrice FROM M_RepostProductPrice "+
      		       " WHERE AD_Org_ID=? AND M_Product_ID=? AND CalendarYear=?"+
      		       ""
      		       ;
      	try
		{
		pstmt = DB.prepareStatement (sql, null);		
		pstmt.setInt(1, AD_Org_ID);
		pstmt.setInt(2, M_Product_ID);
		pstmt.setInt(3, year);
		ResultSet rs = pstmt.executeQuery ();
		while (rs.next ())
		{
			ShipmentPrice = rs.getBigDecimal(1);
			InvoicePrice = rs.getBigDecimal(2);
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
      	if(Type.equals("trns"))
      		return InvoicePrice;
		return ShipmentPrice;
	}	
		
}	
	
