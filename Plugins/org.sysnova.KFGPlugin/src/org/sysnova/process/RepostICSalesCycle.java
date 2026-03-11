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

/**
 *	Process Repost Intercompany Sales Cycle
 *	
 *  @author Masud@Sysnova
 *  @date 21 Nov 10
 *  @version 1.4
 *  @Updated 23 Nov 10
 *  @Updated 24 Nov 10
 *  @Updated 25 Nov 10
 *  @Updated 05 Dec 10
 *  @Updated 09 Jan 11 10:20 AM
 */

public class RepostICSalesCycle extends SvrProcess
{
	private BigDecimal	p_AD_Org_ID= new BigDecimal(0);
	private BigDecimal	p_M_Product_ID= new BigDecimal(0);
	private Timestamp	DateFrom = null;
	private Timestamp	DateTo = null;
	private Timestamp	p_CreatedDateFrom = null;
	private Timestamp	p_CreatedDateTo = null;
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
	ArrayList sorderlist=new ArrayList();
    ArrayList data=new ArrayList();
    MOrder mOrder=null;
    MOrderLine mOrderLine=null;
    String m_DateFrom = "";
    String m_DateTo = "";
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
		}
	  //  prepare
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		m_AD_Org_ID = p_AD_Org_ID.intValue();
		m_M_Product_ID = p_M_Product_ID.intValue();
		m_DateFrom = DB.TO_DATE(DateFrom);
		m_DateTo = DB.TO_DATE(DateTo);
	}
	/**
	 * 	Process Batch
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		String msg = SalesRepost();
		String msg1 = PurchaseRepost();
		return msg+msg1;
		
	}
	
	private String SalesRepost()
	{
		int countSO = 0,countSP = 0,countIN=0;String SSO="";String SSHIP="";String SINVCUS="";
		countSO	= SalesOrder();			
		countSP = Shippment();
		countIN = InvoiceCustomer();
		String msg = "[ SO Reposted:"+countSO+
		             "\nShippment Reposted:"+countSP+
		             "\nInvoice(Cus) Reposted:"+countIN+" ] ";
		for(int i=0;i<SO.size();i++)
		{
			SSO = SSO.concat((SO.get(i)).toString()).concat(",");
		}
		for(int i=0;i<SHIP.size();i++)
		{
			SSHIP = SSHIP.concat((SHIP.get(i)).toString()).concat(",");
		}
		for(int i=0;i<INVCUS.size();i++)
		{
			SINVCUS = SINVCUS.concat((INVCUS.get(i)).toString()).concat(",");
		}
		if(SSO.length() == 0){SSO="0";}if(SSHIP.length() == 0){SSHIP="0";}if(SINVCUS.length() == 0){SINVCUS="0";}
		return msg+"<BR><font color='red'>"+" SO NotPosted:"+SSO+" "+"\n"+" SHIP NotPosted:"+SSHIP+" "+"\n"+
		       " InvCus NotPosted:"+SINVCUS+" "+"</font><BR><BR>";
	}
	private String PurchaseRepost()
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
	
	public int SalesOrder()
	{
		int count = 0;
		boolean salesst = false;
		int OrderID = 0;
		sorderlist = ICSalesOrderReference();
		for (int i = 0; i < sorderlist.size(); i++)
		{
			Vector singleorder=(Vector)sorderlist.get(i);
			OrderID = ((Integer)singleorder.get(1));
			salesst = UpdateOrder(OrderID,'Y');
			if(salesst == true)
			  {count++;
			  }
			else {SO.add(singleorder.get(1));}
			
		}
		return count;
	}
	private int Shippment()
	{
		int count = 0;
		int OrderID = 0;
		boolean shipst = false;
		for (int i = 0; i < sorderlist.size(); i++)
		{
			Vector singleorder=(Vector)sorderlist.get(i);
			OrderID = ((Integer)singleorder.get(1));
			shipst = UpdateShippment(OrderID,'Y');
			if(shipst==true)
			 {count++;			  
			 }
			
		}
		
		return count;
	}
	private int InvoiceCustomer()
	{
		int count = 0;
		int OrderID = 0;
	 	boolean inv = false;
		for (int i = 0; i < sorderlist.size(); i++)
		{
			Vector singleorder=(Vector)sorderlist.get(i);
			OrderID = ((Integer)singleorder.get(1));
			inv = UpdateInvoice(OrderID,'Y');
			if(inv == true)
			 count++;
		} 
		
		return count;
	}	
	private boolean UpdateOrder(int OrderID,char issotrx)
	{
		int OrderLineID = 0;
		int productID = 0;
		int AD_Org = 0;
		BigDecimal currentCost=Env.ZERO;
		BigDecimal QtyOrdered = Env.ZERO;
		String sql1 = "";
		BigDecimal sum = Env.ZERO;
		String docstatus = "";
		
	    mOrder=new MOrder(Env.getCtx(), OrderID , null);
	    
	    docstatus = mOrder.getDocStatus();
	    AD_Org = mOrder.getAD_Org_ID();
		if((mOrder != null) && ((docstatus.equals("CO")) || (docstatus.equals("CL")) || (docstatus.equals("DR"))))
		{
			MOrderLine[] lines = mOrder.getLines();
			for(int i=0;i<lines.length;i++)
			{ // 1107345
				MOrderLine line = lines[i]; 
				System.out.println("OrderID="+line.getC_Order_ID());
			if (line.getM_Product_ID() >  0) {
				productID = line.getM_Product_ID();
//			    if(issotrx == 'Y')
//				      currentCost = priceCalculation(productID,0,AD_Org); 
//				else if(issotrx == 'N')
//				      currentCost =	getProductCost(productID,0,AD_Org);
				currentCost = getInterTransferPrice(productID);
				if(currentCost.compareTo(Env.ZERO)== 0)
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
			 sql1 = " UPDATE C_Order set totallines = "+sum+" "+
	         " ,grandtotal = " +sum+" "+ 
	         " WHERE C_Order_ID = "+OrderID+" "+
	         "";	    
 	         int no = DB.executeUpdate(sql1,null);
 	         if(no == 1) return true; else return false;
 	        // SalesOrder Updated 
		}
		else return false;
		
	}	
	private boolean  UpdateShippment(int OrderID,char issotrx)
	{
		int productID = 0;
		BigDecimal currentCost=Env.ZERO;
		BigDecimal movementQty = Env.ZERO;
		BigDecimal newamt = Env.ZERO;
		String sql1 = "";
		int m_inout_id = 0;
		int m_inoutline_id = 0;
		int AD_Org = 0;
		
		
		sql1 = "SELECT M_InOut_ID FROM M_InOut WHERE C_Order_ID = "+OrderID+" "+
		       " AND posted = 'Y'"+
		       " AND (docstatus = 'CO' or docstatus='CL')"+
		       "";		
		try{
			PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				m_inout_id = rs.getInt(1);
			}
			
		mInout = new MInOut(Env.getCtx(),m_inout_id,null);
		AD_Org = mInout.getAD_Org_ID();
		if(issotrx == 'Y' & m_inout_id != 0 ) // Update Costdetail for Shippment only
		{
			MInOutLine[] mlines = mInout.getLines();
			for(int i=0;i<mlines.length;i++)
			{
				MInOutLine mline = mlines[i];
				m_inoutline_id = mline.getM_InOutLine_ID();
				if (mline.getM_Product_ID() >  0) {
				productID = mline.getM_Product_ID();
				movementQty = mline.getMovementQty().abs();			
				currentCost = getProductCost(productID,0,AD_Org);
				newamt = movementQty.multiply(currentCost).negate();
				if(currentCost.compareTo(Env.ZERO)== 1)
				{	
				sql1 = " UPDATE M_CostDetail "+
				       " set amt = "+newamt+" "+
				       " where m_inoutline_id = "+m_inoutline_id+" "
				       ;
				int no = DB.executeUpdate(sql1,null);
				System.out.println(no);
				}
			 }			   
			}
			
		}
			
		rs.close();
		pstmt.close();

		} catch (SQLException e)
		 {
			if(issotrx == 'Y')
			 SHIP.add((Object)m_inout_id);
			else MR.add((Object)m_inout_id);
			System.out.println(e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
			return false;
		  }
	if(m_inout_id != 0)
	  {
		repostInOut(m_inout_id);
		return true;
	  }	
	else return false;
       
	}	
	//
   private boolean UpdateInvoice(int OrderID,char issotrx)
   {
		int InvoiceID = 0;
		int InvoiceLineID = 0;
		int productID = 0;
		int AD_Org = 0;
		BigDecimal currentCost=Env.ZERO;
		BigDecimal QtyInvoiced = Env.ZERO;
		BigDecimal newamt = Env.ZERO;
		String sql1 = "";
		String sql2 = "";
		BigDecimal sum = Env.ZERO;	
		String docstatus = "";
		
		sql1 = "SELECT C_Invoice_ID FROM C_Invoice WHERE C_Order_ID = "+OrderID+" "+"";		
		try{
			PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				InvoiceID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();	
		 }catch (SQLException e)
		 {
			 System.out.println(e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		 }	
			
		mInvoice=new MInvoice(Env.getCtx(), InvoiceID , null);
		docstatus  = mInvoice.getDocStatus();
		AD_Org = mInvoice.getAD_Org_ID();
		if((mInvoice != null) && ((docstatus.equals("CO")) || (docstatus.equals("CL")) || (docstatus.equals("DR"))))
		{
			MInvoiceLine[] lines = mInvoice.getLines();
			for(int i=0;i<lines.length;i++)
			{
				MInvoiceLine line = lines[i];       
			    
			    if (line.getM_Product_ID() >  0) {
			    	productID = line.getM_Product_ID();
//			    if(issotrx == 'Y')
//			      currentCost = priceCalculation(productID,0,AD_Org); 
//			    else if(issotrx == 'N')
//			      currentCost =	getProductCost(productID,0,AD_Org);
			    currentCost = getInterTransferPrice(productID);
			    if(currentCost.compareTo(Env.ZERO)== 0)
					currentCost = line.getPriceActual();
			    QtyInvoiced = line.getQtyInvoiced();
			    InvoiceLineID = line.getC_InvoiceLine_ID();
			    sql1 = " UPDATE C_InvoiceLine set priceentered = "+currentCost+" "+
			           " ,priceactual = "+currentCost+" "+
			           " ,pricelist = "+currentCost+" "+
			           " ,linenetamt = ("+currentCost+"*"+QtyInvoiced+")" +
			           " ,linetotalamt = ("+currentCost+"*"+QtyInvoiced+")" +
			           " WHERE C_InvoiceLine_ID = "+InvoiceLineID+" "+
			           "";	    
			   	int no = DB.executeUpdate(sql1,null);
				sum = sum.add(currentCost.multiply(QtyInvoiced));
				// Update M_CostDetial incase of Purchase Invoices	
					if(issotrx == 'N')
					{
						newamt = QtyInvoiced.multiply(currentCost);
						sql2 = " UPDATE M_CostDetail "+
					       " set amt = "+newamt+" "+
					       " ,qty = "+QtyInvoiced+" "+
					       " where C_InvoiceLine_ID = "+InvoiceLineID+" "
					       ;
					    int no1 = DB.executeUpdate(sql2,null);
					    System.out.println(no1);
				   }
			    }
			}
		    System.out.println(sum);
			 sql1 = " UPDATE C_Invoice set totallines = "+sum+" "+
	         " ,grandtotal = " +sum+" "+ 
	         " WHERE C_Invoice_ID = "+InvoiceID+" "+
	         "";	    
 	         int no = DB.executeUpdate(sql1,null);
 	         if(no == 1 && ((docstatus.equals("CO")) || (docstatus.equals("CL"))))
 	        	{repostInvoice(InvoiceID); 	        	
 			    return true;
 	        	} else {
 	        		    if(issotrx=='Y')INVCUS.add((Object)InvoiceID);
 	        		    else INVVEN.add((Object)InvoiceID);
 	        		   return false;}
 	        // Invoice Updated  	     
		}  
		else return false; 
   }
   //////////////PO START
   private int PurchaseOrder()
   {
	    int count = 0;
	    int poID = 0;
		boolean purchasest = false;
		for (int i = 0; i < sorderlist.size(); i++)
		{
			Vector singleorder=(Vector)sorderlist.get(i);
			poID = ((Integer)singleorder.get(2));
			purchasest = UpdateOrder(poID,'N');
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
		for (int i = 0; i < sorderlist.size(); i++)
		{
			Vector singleorder=(Vector)sorderlist.get(i);
			OrderID = ((Integer)singleorder.get(2));
			MRst = UpdateShippment(OrderID,'N');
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
		for (int i = 0; i < sorderlist.size(); i++)
		{
			Vector singleorder=(Vector)sorderlist.get(i);
			OrderID = ((Integer)singleorder.get(2));
			inv = UpdateInvoice(OrderID,'N');
			if(inv == true)
			 count++;
		} 
		
		return count;
   }

	private Doc_InOut getInOutDoc(X_M_InOut inOut)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_InOut doc = (Doc_InOut) Doc.get(ass, X_M_InOut.Table_ID, inOut.getM_InOut_ID(), false, inOut.get_TrxName());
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
		MInvoice invoice=new MInvoice(Env.getCtx(),record_id,null);
		Doc_Invoice doc = this.getInvoiceDoc(invoice);
		boolean force=false;
		boolean repost=true;
		String postStr=doc.post(force, repost);
		invoice = null;
		return postStr;
	}	//	repostInvoice
	
	public ArrayList ICSalesOrderReference()
	{
		if(m_M_Product_ID>0)
		{	
	     sql = 
	    	  "SELECT distinct sorder.c_order_id as orderid,sorder.ref_order_id as reference"+
	    	  " FROM"+
	    	  " C_Order sorder"+
	    	  " JOIN C_OrderLine col on(sorder.c_order_id = col.c_order_id)"+
	    	  " JOIN C_Bpartner bp on(sorder.c_bpartner_id = bp.c_bpartner_id)"+
	    	  " WHERE"+ 
	    	  " (sorder.docstatus = 'CO' or sorder.docstatus='CL' or sorder.docstatus='DR')"+
	    	  " AND sorder.AD_Org_ID="+m_AD_Org_ID+" " +
	    	  " AND col.M_Product_ID="+m_M_Product_ID+" " +
	    	  " AND (sorder.dateordered between "+m_DateFrom+" "+"AND "+ m_DateTo+" "+ ")"+
	    	  " AND bp.name like '%IC%'"+
	    	  " AND sorder.issotrx = 'Y'"+
	    	  "";
		}
		else
		{
			sql = 
		    	  "SELECT distinct sorder.c_order_id as orderid,sorder.ref_order_id as reference"+
		    	  " FROM"+
		    	  " C_Order sorder"+
		    	  " JOIN C_OrderLine col on(sorder.c_order_id = col.c_order_id)"+
		    	  " JOIN C_Bpartner bp on(sorder.c_bpartner_id = bp.c_bpartner_id)"+
		    	  " WHERE"+ 
		    	  " (sorder.docstatus = 'CO' or sorder.docstatus='CL' or sorder.docstatus='DR')"+
		    	  " AND sorder.AD_Org_ID="+m_AD_Org_ID+" " +
		    	  " AND (sorder.dateordered between "+m_DateFrom+" "+"AND "+ m_DateTo+" "+ ")"+
		    	  " AND bp.name like '%IC%'"+
		    	  " AND sorder.issotrx = 'Y'"+
		    	  "";
		}
			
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
	
	
	
	//////////////
	private void query()
	{		
//  Previous heoristic 
    /*		
	  MInvoice d = new MInvoice(Env.getCtx(),1172358,get_TrxName());
		
		MInvoiceLine[] lines = d.getLines(false);
		
		for (int i = 0; i < lines.length; i++)
		{
			MInvoiceLine line = lines[i];
			MInOutLine receiptLine = new MInOutLine (getCtx(),line.getM_InOutLine_ID(), get_TrxName());
			BigDecimal matchQty = line.getQtyInvoiced();
			MMatchInv inv = new MMatchInv(getCtx(), 1210063, get_TrxName());
			d.createMatchInvCostDetail(inv,line,receiptLine);						
		}		
	*/

		/*

   SELECT sor.c_order_id as sorder,line.c_orderline_id as lineid,m.name as product,m.m_product_id as pid,line.priceentered,line.qtyordered,
   sor.ref_order_id
   FROM
   C_Order sor 
   JOIN C_Orderline line on(sor.c_order_id = line.c_order_id)
   JOIN M_Product m on(line.m_product_id = m.m_product_id)
   JOIN AD_Org org on(sor.ad_org_id = org.ad_org_id)
   JOIN C_Bpartner bp on(sor.c_bpartner_id = bp.c_bpartner_id)

   WHERE 
   (sor.docstatus = 'CO' or sor.docstatus='CL' )
   AND org.ad_org_id = 1000077
   AND bp.name like '%IC%'
   AND sor.dateordered between '2010-01-01' and '2010-01-31'
   AND sor.issotrx = 'Y'
   ORDER BY sorder


   
  
   
    select currentcostprice,m_product_id from m_cost 
    where ad_org_id=1000077 and C_AcctSchema_ID=1000000 AND M_AttributeSetInstance_ID=0 AND M_CostElement_ID=1000001 
    AND M_CostType_ID=1000000 AND M_Product_ID=1000074


    markup = (currentcostprice+currentcostprice*0.1) -- 688 new price



     update c_orderline set priceentered=688,linenetamt=(688*2)  -- (markup*qtyordered)
     where c_orderline_id=1607254


     update c_order set totallines=(688*2),grandtotal=(688*2)  -- (markup*qtyordered)
     where c_order_id= 1170649     
     


    
		 */
	}
		
}	
	
