package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.TreeMap;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;


/** 
 *  AdvancePayCommission1
 *
 *  @author     Masud @ Sysnova
 *  @version    $Id: AdvancePayCommission1.java,v 1.0 2012/01/01 01:00:44 Extreme Exp $
 *  
 */

public class KFG_AdvancePayCommission1 extends SvrProcess {

	
	
	private int p_C_BPartner_ID;
	private int p_C_Period_ID;
	private int p_C_Activity_ID;
	BigDecimal opening = Env.ZERO;
	BigDecimal balance = Env.ZERO;
	
	private Timestamp m_periodStartDate;
	private Timestamp m_periodEndDate;
	private Timestamp m_StartDate;
	private int duration;
	private Timestamp t_Date;
	
	private String sql;
	Statement s;
	ResultSet rs;
	PreparedStatement pstmt;
    private TreeMap<Timestamp, Vector> map = new TreeMap<Timestamp, Vector>();
    private ArrayList al = new ArrayList(); 
    private ArrayList<Timestamp> salesDate = new ArrayList<Timestamp>();
    private ArrayList<Timestamp> resetIT = new ArrayList<Timestamp>();
    private Vector vt = new Vector(); 
	 
    
    private Timestamp minDateInvoiced = null;
    private int totalInvoiceDate = 0;
	
	/** Logger */
	private static CLogger s_log = CLogger.getCLogger(KFG_AdvancePayCommission1.class); 
	
	private static String		s_insert = "INSERT INTO T_AdvancePayCommission "
		+ "(AD_PInstance_ID , DocumentNo, DateInvoiced,"
		+ " AD_Client_ID, AD_Org_ID, Created,CreatedBy, Updated,UpdatedBy,"
		+ " M_Product_ID, Qty, Price, LineNetAmt,"
		+ " CommissionAmt,AvailableAmt, C_BPartner_ID, C_Period_ID, C_Activity_ID, MinimumAmt, Day " 
		+ ")";

	// private ArrayList<Integer>

	/**
	 * The prepare function is called first and is used to load parameters which
	 * are passed to the process by the framework. Parameters to be passed are
	 * configured in Report & Process -> Parameter.
	 * 
	 */
	@Override
	protected void prepare() 
	{

		// Each Report & Process parameter name is set by the field DB Column
		// Name
		for (ProcessInfoParameter para : getParameter()) {
			if (para.getParameter() == null)
				;
			else if (para.getParameterName().equals("C_BPartner_ID")){ 
				p_C_BPartner_ID = ((BigDecimal)para.getParameter()).intValue();
			}
			else if (para.getParameterName().equals("C_Period_ID")){
				p_C_Period_ID = ((BigDecimal)para.getParameter()).intValue();  				
			}
			else if (para.getParameterName().equals("C_Activity_ID")){
				p_C_Activity_ID = ((BigDecimal)para.getParameter()).intValue(); 	
			} 
			
		}
		
		prepareminDateInvoice(); 
		
		if(p_C_Period_ID>0)
		  prepareStartEndDate(p_C_Period_ID);		  
		int recordId = getRecord_ID();
		
		
	}
	
	/**
	 * The doIt method is where your process does its work
	 */
	@Override
	protected String doIt() throws Exception  
	{ 				
		opening = oneOpeningBalance("<=" ,minDateInvoiced );   
		balance = opening;
		populateDayBalance(opening);
		populateSalesDate();
		calculateCommision();  
		dispose(); 
		return "Printing..."; 
	}

	private void dispose() 
	{
		map.clear();		
		salesDate.clear();
		map = null;
		salesDate = null;		
	}


	private void prepareminDateInvoice() 
	{

		sql = "Select min(dateinvoiced) From C_invoice WHERE C_BPartner_ID = '"+p_C_BPartner_ID+"' " + "And C_Activity_ID='"+p_C_Activity_ID+"' ";		
    	try
    	{
    		pstmt = DB.prepareStatement(sql, null);
    	    rs = pstmt.executeQuery();
    		if (rs.next())
    		{
    			minDateInvoiced = rs.getTimestamp(1);    			
    		}
    		else
    			log.info("No Value " + sql);
    	}
    	catch (Exception e){ log.log(Level.SEVERE, sql, e);}
    	finally{ DB.close(rs, pstmt);rs = null; pstmt = null;}
	}

	private void calculateCommision() 
	{
		
		//
		sql = "DELETE FROM T_AdvancePayCommission WHERE createdby = "+getAD_User_ID();   
		int no1 = DB.executeUpdate(sql, null); 
		//		
		BigDecimal minBalance = Env.ZERO;
		int daysOnCommission = 0;
		String sql = "";
		int M_Product_ID = 0;
		String DocumentNo = "";
		BigDecimal qty = Env.ZERO;
		BigDecimal price = Env.ZERO;
		BigDecimal totalLineAmt = Env.ZERO;
		BigDecimal commission = Env.ZERO;
		BigDecimal tempQty = Env.ZERO;
		BigDecimal available = Env.ZERO;
		
		
		for(Timestamp date: salesDate)
		{
			
			minBalance = minBalance(date , 7);
			if(minBalance.compareTo(Env.ZERO) == 0 || minBalance.compareTo(Env.ZERO) == -1) { //whether minBalance<0				
				minBalance = minBalance(date ,4);
				daysOnCommission = 4;
			}
			else daysOnCommission = 7;
			  
							
			if(minBalance.compareTo(Env.ZERO) == -1) { //whether minBalance<0	
				minBalance = Env.ZERO;
				daysOnCommission = 0; 
			}
			
			//Only For positive
			if(minBalance.compareTo(Env.ZERO) == 1)  
			{			
				////
				sql =	" SELECT documentno,m_product_id,sum(qtyinvoiced),round(avg(priceactual),4),sum(linenetamt) "+
			      		" FROM" +
			      		" C_Invoice i " +
			      		" JOIN C_InvoiceLine iline on (i.C_Invoice_ID = iline.C_Invoice_ID) " + 
			      		" WHERE " +
			      		" i.issotrx = 'Y' " +
			      		" and i.c_bpartner_id =  '"+p_C_BPartner_ID+"' and i.c_activity_id = '"+p_C_Activity_ID+"' " +
			      		" and i.docstatus in('CO','CL') " +
			      		" and i.dateinvoiced = '"+date+"' "+
			      		" and iline.m_product_id is not null "+   
			      		" group by documentno,m_product_id "+ 
			      		"" ;
				 
				 pstmt = DB.prepareStatement(sql, get_TrxName());
			     try {
					rs = pstmt.executeQuery();
					while(rs.next())
					{
						DocumentNo = rs.getString(1);
						M_Product_ID = rs.getInt(2);
						qty = rs.getBigDecimal(3, 2);
						price = rs.getBigDecimal(4);
						totalLineAmt = rs.getBigDecimal(5, 4);
						if(totalLineAmt.compareTo(minBalance) == 1)
						{
							tempQty = minBalance.divide(price, 4);
							if(daysOnCommission==4)
								commission = tempQty.multiply(new BigDecimal(0.5));
							else if (daysOnCommission==7)
								commission = tempQty; 
							available = Env.ZERO; 
						}
						else if (minBalance.compareTo(totalLineAmt) == 1)
						{
							if(daysOnCommission==4)
								commission = qty.multiply(new BigDecimal(0.5));
							else if (daysOnCommission== 7)
								commission = qty;
							
							available = minBalance.subtract(totalLineAmt);
						}
												
									
						Vector m = new Vector();
						m.add(map.get(date).get(0));
						BigDecimal preComm = (BigDecimal)map.get(date).get(1);   
						if(daysOnCommission==4)
						  m.add(commission.multiply(price).multiply(new BigDecimal(2)).add(preComm).divide(Env.ONE, BigDecimal.ROUND_HALF_DOWN , 4));	
						 
						else
							m.add(commission.multiply(price).add(preComm).divide(Env.ONE, BigDecimal.ROUND_HALF_DOWN , 4));						
						m.add(available);
					    map.remove(date); 
					    map.put(date, m);
						
						
					//Persistance Start
					 	StringBuffer sb = new StringBuffer (s_insert);
						sb.append("Values ").append("(");
						sb.append(getAD_PInstance_ID()).append(",");
						sb.append(DocumentNo).append(",").append("'"+date+"'").append(",");
						
						sb.append(getAD_Client_ID()).append(",").append("0");
						sb.append(", SysDate,").append(getAD_User_ID())
						.append(",SysDate,").append(getAD_User_ID()).append(",");
						sb.append(M_Product_ID).append(",");
						sb.append(qty).append(",");
						sb.append(price).append(",");
						sb.append(totalLineAmt).append(",");
						sb.append(commission).append(",");
						sb.append(available).append(",");
						sb.append(p_C_BPartner_ID).append(",");
						sb.append(p_C_Period_ID).append(",");
						sb.append(p_C_Activity_ID).append(",");
						sb.append(minBalance).append(",");      
						sb.append(daysOnCommission);	     	
						
						sb.append(")"); 
						System.out.println("sql="+sb);
						int no = DB.executeUpdate(sb.toString(), get_TrxName());
						log.fine("Report Lines = " + no);
						minBalance = available;
						
					}
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				finally{
					DB.close(rs, pstmt);
					rs = null;pstmt = null;
				}
				
			}//	
				
			
			
			// System.out.println("Date:"+date+" minBalance:"+minBalance+" commission:"+commission);
			
		}
		
	}



	private BigDecimal minBalance(Timestamp From , int size)
	{
		int count = 1;
		Timestamp Date = null;
		BigDecimal min = new BigDecimal(-1);
		BigDecimal balance = Env.ZERO;
		BigDecimal commission = Env.ZERO;
		BigDecimal available = Env.ZERO;
		for(int i=0; i<size ; i++)
		{
			//Date = new Timestamp(From.getTime() - (count*24*60*60*1000));
			Date = getYesterday(From,count);
			Vector v = map.get(Date);
			if(v == null)
				return Env.ZERO;
			
			balance = (BigDecimal)v.get(0);
			commission = (BigDecimal)v.get(1);
			available = (BigDecimal)v.get(2);
			if(commission.compareTo(Env.ZERO) == 0)
			{
				if ((min.compareTo(balance) == 1) || min.compareTo(new BigDecimal(-1)) == 0){
					min = balance;
				}
			}
//			if(commission == 0)
//			{
//				if(min > balance || min == -1){
//					min = balance;				
//				}
//			}
			else if(available.compareTo(Env.ZERO) == 0)
				return Env.ZERO;
			
			else if (commission.compareTo(Env.ZERO) == 1 && available.compareTo(Env.ZERO) == 1)
			{
				if(min.compareTo(available) ==  1 || min.compareTo(new BigDecimal(-1)) == 0){
					min = available;
				}
			}
//			else if(commission > 0 && available>0 )
//			{			
//				if(min > available || min == -1){
//					min = available;				
//				}		
//				
//			}  
			
								
			count++;
		}
		
		return min;
	}



	private Timestamp getYesterday(Timestamp from, int day) {
	
		 Calendar cal = Calendar.getInstance();
		 cal.setTimeInMillis(from.getTime());
		 cal.add (Calendar.DATE, -day);		 
		 return new Timestamp(cal.getTime().getTime()); 
		
	}



	private Timestamp getTomorow(Timestamp t_Date) 
	{		
		 Calendar cal = Calendar.getInstance();
		 cal.setTimeInMillis(t_Date.getTime());
		 cal.add (Calendar.DATE, 1);		
		 return new Timestamp(cal.getTime().getTime()); 		
 
	}


	private void populateSalesDate() 
	{ 
		String sql = ""; 
		sql = 
		  " Select distinct ii.dateinvoiced "+
	      " FROM" +
	      " C_Invoice ii " +
	      " WHERE " +
	      " ii.issotrx = 'Y' " +
	      " and ii.c_bpartner_id =  '"+p_C_BPartner_ID+"' and ii.c_activity_id = '"+p_C_Activity_ID+"' " +
	      " and ii.docstatus in ('CO','CL') " +
	      " and (ii.dateinvoiced between '"+minDateInvoiced+"' and '"+m_periodEndDate+"' ) "+
	      " order by 1 "+
	      "" ; 
		pstmt = DB.prepareStatement(sql, get_TrxName());
		try {
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				salesDate.add(rs.getTimestamp(1));
			}  
			
		} catch (SQLException e) {
			
			e.printStackTrace();
		}
		finally
        {
            DB.close(rs , pstmt);
            rs= null;
            pstmt = null;
        }
		
		
		
	} 



	private void populateDayBalance(BigDecimal opening) 
	{
	
		BigDecimal t_balance = Env.ZERO;
		BigDecimal t_dayBalance = Env.ZERO;
	    Timestamp nextDate = null;	    
        Vector v= new Vector();
        v.add(opening);   //Balance
        v.add(Env.ZERO); //Commission
        v.add(Env.ZERO); //Available to get Commission in future
 		map.put(minDateInvoiced,v ); 
		t_Date = minDateInvoiced;
		for(int i=1;i<(duration);i++) 
		{  		 
		  nextDate = getTomorow(t_Date);			
		  t_dayBalance = oneOpeningBalance("=" , nextDate);  
		  balance = balance.add(t_dayBalance); 
		  Vector p = new Vector();
		  p.add(balance);	
		  p.add(Env.ZERO); //Commission
	      p.add(Env.ZERO); //Available to get Commission in future
		  map.put(nextDate, p);
		  t_Date =  nextDate; 
		//  
		}
		 
	}


	private void undoIT() 
	{
		for(Timestamp t: resetIT) 
		{
			Vector v = map.get(t);
			int bal = (Integer)v.get(0);
			int com = (Integer)v.get(1);
			int minMaintainBal = (Integer)v.get(2);
			char statu = (Character)v.get(3);
			char changeTo =  ' ';
			if(statu == 'F')
				changeTo = 'T';
			else changeTo = 'F';
			map.remove(t);
            Vector w = new Vector();
            w.add(bal);w.add(com);w.add(minMaintainBal);w.add(changeTo);
            map.put(t, w);
			
		}
		
	}


	private BigDecimal oneOpeningBalance(String op, Timestamp Date) {
		
		// selecting sales for specific product type
		String sql = null;
		BigDecimal openSales = Env.ZERO;
		BigDecimal openPay = Env.ZERO;
		BigDecimal cashOpenPay = Env.ZERO;
		BigDecimal opening = Env.ZERO;
        
		sql = " Select coalesce(sum(coalesce(CASE when lower(dt.name) not like '%ar credit memo' then ii.grandtotal else ii.grandtotal*-1 END,0)),0) as grandtotal "+
		      " from" +
		      " c_invoice ii " +
		      " join c_doctype dt on(ii.c_doctype_id = dt.c_doctype_id) " +
		      " where " +
		      " ii.issotrx = 'Y' " +
		      " and ii.c_bpartner_id =  '"+p_C_BPartner_ID+"' and ii.c_activity_id = '"+p_C_Activity_ID+"' " +
		      " and ii.docstatus in('CO','CL') " +
		      " and ii.dateinvoiced "+op+" '"+Date+"' "+
		      "" ;
		openSales  = getSQLValueBD(sql); 
		
		sql = 	" select coalesce(sum(CASE when lower(dt.name) not like '%ar credit memo' then pay.payamt else pay.payamt*-1 END),0) "+
				" from" +
				" c_payment pay "+
				" join c_doctype dt on(pay.c_doctype_id = dt.c_doctype_id) " +
				" where " +
				" pay.c_bpartner_id = '"+p_C_BPartner_ID+"' and pay.c_activity_id =  '"+p_C_Activity_ID+"' " +
				" and pay.docstatus in('CO','CL') " +
				" and pay.datetrx  "+op+" '"+Date+"' "+
				"" ;
		openPay = getSQLValueBD(sql);
		
		sql = 	"  select coalesce(sum(cl.amount ),0) "+
	      	  	" from" +
	      	  	" c_cashline cl "+
	      	  	" join c_cash cs on(cl.c_cash_id = cs.c_cash_id) " +
	      	  	" join c_invoice inv on(cl.c_invoice_id = inv.c_invoice_id) "+
	      	  	" where " +
	      	  	" cl.c_invoice_id is not NULL  " +
	      	  	" and cs.docstatus in('CO','CL') " +
	      	  	" and inv.c_bpartner_id = '"+p_C_BPartner_ID+"' and inv.c_activity_id =  '"+p_C_Activity_ID+"' " +
		  		" and cs.dateacct "+op+" '"+Date+"' "+ 
		  		"";
		cashOpenPay = getSQLValueBD(sql);  
		
		opening = (openPay.add(cashOpenPay)).subtract(openSales); 
		sql = null;
		return opening; 
  	
		
	}



	private BigDecimal getSQLValueBD(String sql) {
		
		BigDecimal retValue = Env.ZERO;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());			
			rs = pstmt.executeQuery();
			while(rs.next())
			{
				retValue = rs.getBigDecimal(1, 4);
			}
			
		} catch (SQLException e) {			
			e.printStackTrace();
		}
		finally{
			DB.close(rs , pstmt);
			rs = null;pstmt = null;
		}
		
		return retValue;
	}



	private int getProductID(String Value){
	    return DB.getSQLValue(get_TrxName(), "SELECT M_Product_ID FROM M_Product WHERE value= '"+Value+"' ");
		
	}

	private void prepareStartEndDate(int p_C_Period_ID) {
		
		String sql = 
			    " SELECT startdate,enddate,cast(extract(day from (enddate-'"+minDateInvoiced+"')) as int)+1 as duration" +
				" ,(startdate-7) FROM C_Period WHERE C_Period_ID = "+p_C_Period_ID;	
		
		try {
			pstmt = DB.prepareStatement(sql, null); 
			rs = pstmt.executeQuery();
			while(rs.next())
			{
				m_periodStartDate  =rs.getTimestamp(1);
				m_periodEndDate = rs.getTimestamp(2); 
				duration = rs.getInt(3);
				m_StartDate = rs.getTimestamp(4);
			} 
		} catch (SQLException e) {
		
			e.printStackTrace();
		}
		finally{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		
	}
	
	/**
	 * Post process actions (outside trx). Please note that at this point the
	 * transaction is committed so you can't rollback. This method is useful if
	 * you need to do some custom work when the process complete the work (e.g.
	 * open some windows).
	 * 
	 * @param success
	 *            true if the process was success
	 * @since 3.1.4
	 */
	@Override
	protected void postProcess(boolean success) { 
		if (success) {

		} else {

		}
	}
	

}





//
//	Calendar origDay = Calendar.getInstance();
//	System.out.println ("Original Date: " + origDay.getTime());
//	Calendar nextDay = (Calendar) origDay.clone();
//	nextDay.add (Calendar.DAY_OF_YEAR, 1);
//	System.out.println ("Next Day: " + nextDay.getTime()); 
//
//	  int MILLIS_IN_DAY = 1000 * 60 * 60 * 24;
//	  long l =1289199600000L;
//	  
//	  Date date = new Date();
//	  Timestamp ee = new Timestamp(System.currentTimeMillis());
//	  SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yy");
//	  String prevDate = dateFormat.format(date.getTime() - MILLIS_IN_DAY);
//	  String currDate = dateFormat.format(date.getTime());
//	  String nextDate = dateFormat.format(date.getTime() + MILLIS_IN_DAY);
//	  System.out.println("Previous date: " + prevDate);
//	  System.out.println("Currnent date: " + currDate);
//	  System.out.println("Next date: " + nextDate); 





//SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
//String currDate = dateFormat.format(t_Date.getTime());
//
//
//
//Date temp = new Date(t_Date.getTime());
//String errors = null;
//Timestamp error = null;
// String sqls = "SELECT current_date+cast('1 day' as interval)";
// pstmt = DB.prepareStatement(sqls, null);
// try {
//	rs = pstmt.executeQuery();
//	while(rs.next())
//	{
//		 errors = rs.getString(1)+"";
//		System.out.println(errors);
//	}
//} catch (SQLException e) {		
//	e.printStackTrace();
//}
 
//	String str_date="11-June-07";
// DateFormat formatter ; 
// Date date ; 
//  formatter = new SimpleDateFormat("dd/MM/yy");
//  try {
//	date = (Date)formatter.parse(str_date); 
//	System.out.println(date);
//} catch (ParseException e1) {
//	
//	e1.printStackTrace();
//}
//