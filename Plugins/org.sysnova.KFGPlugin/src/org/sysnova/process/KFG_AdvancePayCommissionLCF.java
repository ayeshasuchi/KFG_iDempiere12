package org.sysnova.process;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.TreeMap;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

/** 
 *  AdvancePayCommission for advance commission of Layer DOC (Female Only)
 *
 *  @author Created shyamal@Sysnova.com   on 31-10-2019
 */

public class KFG_AdvancePayCommissionLCF extends SvrProcess {

	private int p_C_BPartner_ID=0;
	private int p_C_BP_Group_ID=0;
	private int p_C_Activity_ID;
	private Timestamp p_DateFrom;
	private Timestamp p_DateTo;
	BigDecimal opening = Env.ZERO;
	BigDecimal balance = Env.ZERO;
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
 	BigDecimal minBalance = Env.ZERO;
 	BigDecimal minBalance1= Env.ZERO;
	int daysOnCommission = 0;
	int M_Product_ID = 0;
	String DocumentNo = null;
	String productName = null;
	BigDecimal qty = Env.ZERO;
	BigDecimal price = Env.ZERO;
	BigDecimal totalLineAmt = Env.ZERO;
	BigDecimal commission = Env.ZERO;
	BigDecimal tempQty = Env.ZERO;
	BigDecimal available = Env.ZERO;
	int AD_Org_ID=0;
	int dayCount=0;
	
	Boolean isCommitBP = true; //===Added by Shusmita on 2023-09-16
	String isDelete = "N";

	ArrayList SortedPaymentdata =new ArrayList();
	
	/** Logger */
	private static CLogger s_log = CLogger.getCLogger(KFG_AdvancePayCommissionLCF.class); 
	
	private static String		s_insert = "INSERT INTO T_AdvancePayCommission "
		+ "(AD_PInstance_ID , DocumentNo, DateInvoiced,"
		+ " AD_Client_ID, AD_Org_ID, Created,CreatedBy, Updated,UpdatedBy,"
		+ " M_Product_ID, Qty, Price, LineNetAmt,"
		+ " CommissionAmt,AvailableAmt,C_BP_Group_ID,C_BPartner_ID, C_Activity_ID, MinimumAmt,DateFrom,DateTo, Day " 
		+ ")";  //C_BP_Group_ID,

	/**
	 * The prepare function is called first and is used to load parameters which
	 * are passed to the process by the framework. Parameters to be passed are
	 * configured in Report & Process -> Parameter.
	 * 
	 */
	@Override
	protected void prepare() 
	{
		for (ProcessInfoParameter para : getParameter()) {
			if (para.getParameter() == null)
				;
			else if (para.getParameterName().equals("C_BP_Group_ID")){ 
				p_C_BP_Group_ID = ((BigDecimal)para.getParameter()).intValue();
			}
			else if (para.getParameterName().equals("C_BPartner_ID")){ 
				p_C_BPartner_ID = ((BigDecimal)para.getParameter()).intValue();
			}
			else if (para.getParameterName().equals("C_Activity_ID")){
				p_C_Activity_ID = ((BigDecimal)para.getParameter()).intValue(); 	
			}
			else if (para.getParameterName().equals("DateFrom")){
				p_DateFrom = ((Timestamp)para.getParameter()); 	
			}
			else if (para.getParameterName().equals("DateTo")){
				p_DateTo = ((Timestamp)para.getParameter()); 	
			}
			else if (para.getParameterName().equals("isDelete")){
				isDelete = ((String)para.getParameter()); 	
			}
		}
	   Date d = p_DateFrom;
       Date prev7Day = new Date(d.getTime() - 604800000);   //(7 * 24 * 3600 * 1000 ) 7 days in millisecond;
       SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
	   Calendar c = Calendar.getInstance();
	   String dateString= dateFormat.format(prev7Day);
		   try {
			c.setTime(dateFormat.parse(dateString));
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	   minDateInvoiced = new Timestamp(c.getTimeInMillis());
	   prepareStartEndDate();		  
		
	   p_C_Activity_ID=1000006;   //layer chick
	}
	
	/**
	 * The doIt method is where your process does its work
	 */
	@Override
	
	protected String doIt() throws Exception  
	{ 	
		/*String sqll = "DELETE FROM T_AdvancePayCommission WHERE C_Activity_ID="+p_C_Activity_ID+" and C_BP_Group_ID= "+p_C_BP_Group_ID;    //createdby = "+getAD_User_ID();
		int no1 = DB.executeUpdate(sqll, null);*/
		
		if(isDelete.equals("Y")) {
			String sqll = "DELETE FROM T_AdvancePayCommission WHERE C_Activity_ID="+p_C_Activity_ID+""
					+ " and C_BP_Group_ID= "+p_C_BP_Group_ID
					+ " and (datefrom::date between '"+p_DateFrom+"' and '"+p_DateTo+"') ";
			if(p_C_BPartner_ID!=0)
			{
				sqll+= " and C_BPartner_ID="+p_C_BPartner_ID+"";
			}//createdby = "+getAD_User_ID();
			int no1 = DB.executeUpdate(sqll, null);
			System.out.println("Deleted============"+no1);
		}
		
		int cnt=0;
		int saveBP=0;
		int notSavedBP=0;
		
		String sql="select C_BPartner_ID from C_BPartner where ad_client_id=1000000 and isactive='Y'";
		if(p_C_BP_Group_ID!=0)
		{
			sql+= " and C_BP_Group_ID="+p_C_BP_Group_ID+"";
		}
		if(p_C_BPartner_ID!=0)
		{
			sql+= " and C_BPartner_ID="+p_C_BPartner_ID+"";
		}
		//===Added by shusmita on 2023-09-14
		
		String extraCond=" Select distinct c_bpartner_id from t_advancepaycommission "
				+ " where (datefrom::date between '"+p_DateFrom+"' and '"+p_DateTo+"') "
						+ " and c_activity_id = '"+p_C_Activity_ID+"'  \n"  ;
		
		if(p_C_BP_Group_ID!=0)
		{
			extraCond+= " and C_BP_Group_ID="+p_C_BP_Group_ID+"";
		}
		if(p_C_BPartner_ID!=0)
		{
			extraCond+= " and C_BPartner_ID="+p_C_BPartner_ID+"";
		}	
		
		
		
		sql+= " and C_BPartner_ID not in ("+ extraCond+")";
		
		sql+="and C_BPartner_ID in ( Select distinct ii.C_BPartner_ID  FROM C_Invoice ii  \n" + 
				" WHERE  ii.issotrx = 'Y'   \n" + 
				" and ii.c_activity_id = '"+p_C_Activity_ID+"'  \n" + 
				" and ii.docstatus in ('CO','CL')  \n" + 
				" and (ii.dateacct::date between '"+p_DateFrom+"' and '"+p_DateTo+"' )  \n" + 
				" and (select C_BP_Group_ID from C_BPartner where C_BPartner_ID=ii.C_BPartner_ID) = "+p_C_BP_Group_ID+"\n" + 
				"order by 1 )";
		//===End by Shusmita
		sql+= " order by C_BPartner_ID ";
		
		
		ResultSet rsBp=null;
		PreparedStatement pstmtBp=null;
		pstmtBp = DB.prepareStatement(sql, get_TrxName());
		try {
			rsBp = pstmtBp.executeQuery();
			while (rsBp.next())
			{
				isCommitBP=true;
				p_C_BPartner_ID=rsBp.getInt(1);
				opening = oneOpeningBalance("<=" ,minDateInvoiced );   
				balance = opening;
				populateDayBalance(opening);
				populateSalesDate();
				calculateCommision();  
				//===Adde by Shusmita on 2023-07-11
				if(isCommitBP) {
					this.commit();
					saveBP=saveBP+1;
				}
				else {
					this.rollback();
					notSavedBP=notSavedBP+1;
				}
				//====End by Shusmita
				dispose(); 
				cnt++;
				//if(cnt==6) break;
			}  
			
		} catch (SQLException e) {
			
			e.printStackTrace();
		}
		finally
        {
            DB.close(rsBp , pstmtBp);
            rsBp= null;
            pstmtBp = null;
        }
		//return "Calculated for "+cnt+" BP; Run the Report to get work sheet" ;
		
		 //===Added by Shusmita on 2023-07-11
		return "Calculated for "+cnt+" BP; Saved BP : "+saveBP+" ; Not Saved BP : "+notSavedBP+" ; Run the Report to get work sheet" ;
	}


	private void dispose() 
	{
		map.clear();		
		salesDate.clear();
		SortedPaymentdata.clear();
	//	map = null;
	//	salesDate = null;		
	}

	
	
	private void calculateCommision() 
	{
		BigDecimal commPrice = Env.ZERO;
		for(Timestamp date: salesDate)
		{
			if(SortedPaymentdata.size()>0)
		    	SortedPaymentdata.clear();
			
			minBalance=Env.ZERO;
			BigDecimal paidAmt=Env.ZERO;
			BigDecimal TotalPaidAmt=Env.ZERO;
			BigDecimal	currentBalance = Env.ZERO;
			Vector v = map.get(date);
			currentBalance = (BigDecimal)v.get(0);
			
			minBalance = minBalance(date , 7);
				if(minBalance.compareTo(Env.ZERO) == 0 || minBalance.compareTo(Env.ZERO) == -1)
				{
					daysOnCommission = 0;
				}
				else
				{
					daysOnCommission = 7;
				}
					sql =	" SELECT documentno,p.m_product_id,sum(qtyinvoiced),round(avg(priceactual),4),sum(linenetamt),i.ad_org_id,p.name as product "+
			      		" FROM" +
			      		" C_Invoice i " +
			      		" JOIN C_InvoiceLine iline on (i.C_Invoice_ID = iline.C_Invoice_ID) " +
			      		" join m_product p on(iline.m_product_id=p.m_product_id) "+
			      		" WHERE " +
			      		" i.issotrx = 'Y' " +
			      		" and i.c_bpartner_id =  '"+p_C_BPartner_ID+"' and i.c_activity_id = '"+p_C_Activity_ID+"' " +
			      		" and i.docstatus in('CO','CL') " +
			      		" and i.dateacct::date = '"+date+"' "+
			      		//" and iline.m_product_id is not null "+
			      		" and iline.m_product_id is not null and lower(p.name) like '%female%'"+   
			      		" group by i.ad_org_id,i.documentno,p.m_product_id,p.name order by i.ad_org_id,i.documentno "+ 
			      		"" ;
				 
				 pstmt = DB.prepareStatement(sql, get_TrxName());
			     try {
					rs = pstmt.executeQuery();
					int check = 0;
					while(rs.next())
					{
						DocumentNo = rs.getString(1);
						M_Product_ID = rs.getInt(2);
						qty = rs.getBigDecimal(3, 2);
						price = rs.getBigDecimal(4);
						totalLineAmt = rs.getBigDecimal(5, 4);
						AD_Org_ID=rs.getInt(6);
						productName = rs.getString(7);
						
						Pattern p = Pattern.compile(".*Female.*",Pattern.CASE_INSENSITIVE);
				        Matcher m = p.matcher(productName);
				        boolean isFemale=m.matches();
				        
				        if(minBalance.compareTo(totalLineAmt)>=0) {
				        	minBalance1 =totalLineAmt; 
				        }
				        else 
			        	{
				        	minBalance1 = minBalance;
			        	}
				        qty = minBalance1.divide(price,0,RoundingMode.HALF_UP);
				     if((minBalance.compareTo(Env.ZERO) == 1) && totalLineAmt.compareTo(Env.ZERO) == 1 && isFemale && currentBalance.compareTo(totalLineAmt)>=0)
				     {
				        if ((minBalance.compareTo(totalLineAmt) >=0))
						{
				        		commission = qty.multiply(new BigDecimal(0.5));
				        		
								//commission = qty.multiply(commPrice);
								saveData(date);
								minBalance=minBalance.subtract(totalLineAmt);
								paidAmt=totalLineAmt;
								TotalPaidAmt=TotalPaidAmt.add(paidAmt);
								currentBalance=currentBalance.subtract(totalLineAmt);
						}
				        ///else if((totalLineAmt.compareTo(minBalance) >= 0) && (minBalance.compareTo(Env.ZERO) == 1))
				        else if ((minBalance.compareTo(totalLineAmt.divide(new BigDecimal(2))) >=0))
						{
								///qty = minBalance.divide(price,0,RoundingMode.HALF_UP);
				        		commission = qty.multiply(new BigDecimal(0.25));
								//commission = qty.multiply(commPrice);
								saveData(date);
								minBalance=Env.ZERO;
								currentBalance=currentBalance.subtract(totalLineAmt);
						}
				        else if ((minBalance.compareTo(totalLineAmt.divide(new BigDecimal(2))) ==-1))
						{
				        		qty = minBalance.divide(price,0,RoundingMode.HALF_UP);
				        		saveData(date);
				        		minBalance=Env.ZERO;
				        		currentBalance=currentBalance.subtract(totalLineAmt);
						}
				     }
				     else  if((minBalance.compareTo(Env.ZERO) == 1) && totalLineAmt.compareTo(Env.ZERO) == 1 && !isFemale)
				     {
				    	 	commission = Env.ZERO;
							saveData(date);
							minBalance=minBalance.subtract(totalLineAmt);
							paidAmt=totalLineAmt;
							TotalPaidAmt=TotalPaidAmt.add(paidAmt);
							currentBalance=currentBalance.subtract(totalLineAmt);
				     }
				     
//	//////Own Bank////////////////
				        BigDecimal OwnPayment = Env.ZERO;
						BigDecimal linenetamt = Env.ZERO;
						linenetamt = totalLineAmt;
						BigDecimal linenetamt_u = Env.ZERO;
						linenetamt_u = linenetamt;
						Date date1 = null;
						SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
						
						//if(commission4days == true)
						//{
							commission = Env.ZERO;
							
//							if(check==0)
//							{
//								//OwnBankBalance(date ,3);
//								OwnBankBalance(date ,0);
//								check++;
//							}
							if (SortedPaymentdata.size()<1) {
								OwnBankBalance(date ,0);
							}
							for(int i =0;i<SortedPaymentdata.size();i++)
							{
								Vector v_new=(Vector)SortedPaymentdata.get(i);
								BigDecimal PaymentAmt = Env.ZERO;
								
								String status = (String)v_new.get(2);
								Date PayDate = (Date)v_new.get(0);
								PaymentAmt = (BigDecimal)v_new.get(1);
							
								
								if(PaymentAmt.compareTo(Env.ZERO)==0)
									continue;
								
				
								
								if(linenetamt.compareTo(PaymentAmt) == 1 && linenetamt.compareTo(Env.ZERO)==1)
								{
									linenetamt = linenetamt.subtract(PaymentAmt);
									
									v_new.set(1,Env.ZERO);
									SortedPaymentdata.set(i, v_new);
									
									if(status.equals("own") ==true)
									{
										
											OwnPayment = OwnPayment.add(PaymentAmt);
									
										
									}
									if(linenetamt.compareTo(Env.ZERO) == 0)
									{
										totalLineAmt = OwnPayment;
										break;
									}
	
								}
								else if (linenetamt.compareTo(Env.ZERO)==1 && ((PaymentAmt.compareTo(linenetamt) == 1) || (PaymentAmt.compareTo(linenetamt) == 0)))
								{
									
									if(status.equals("own") ==true)
									{
										
											OwnPayment = OwnPayment.add(linenetamt);
										
									}
									
									BigDecimal Deduction = PaymentAmt.subtract(linenetamt);
									v_new.set(1,(Deduction));
									SortedPaymentdata.set(i,v_new);
									linenetamt = linenetamt.subtract(linenetamt);
									if(linenetamt.compareTo(Env.ZERO) == 0)
									{
										totalLineAmt = OwnPayment;
										//break;
									}	
								}
								

							} // end for loop
								if(OwnPayment.compareTo(Env.ZERO) == 1)
								{
									qty = OwnPayment.divide(price,0,RoundingMode.HALF_UP);
				    				commission = commission.add(qty.multiply(new BigDecimal(0.5)));
									saveData(date);
								}
				}
			}
			catch (SQLException e) {
				e.printStackTrace();
			}
			finally{
				DB.close(rs, pstmt);
				rs = null;pstmt = null;
			}
		}
	}

	
	private void OwnBankBalance(Timestamp From , int size)
	{
		Timestamp prevDate = null;;;
		Timestamp prevMinDate = null;
		prevDate = getYesterday(From,1);
		prevMinDate = getYesterday(From,size);
		//OwnOpeningBalance("<=" , prevMinDate,prevDate);
		OwnOpeningBalance("<=" , From,prevDate);
	}

	private BigDecimal minBalance(Timestamp From , int size)
	{
		Timestamp prevDate = null;;;
		Timestamp prevMinDate = null;
		BigDecimal availBalance =Env.ZERO;
		BigDecimal openingBalance = Env.ZERO;
		BigDecimal bwTotCollection = Env.ZERO;
		BigDecimal prevMinDateBalance = Env.ZERO;
		prevDate = getYesterday(From,1);
		prevMinDate = getYesterday(From,size-1);
		prevMinDateBalance = oneOpeningBalance("<=" , prevMinDate); 
		if(!(prevMinDateBalance.compareTo(Env.ZERO)==1))
		{
			return availBalance;
		}
		openingBalance = oneOpeningBalance("<=" , prevDate); 
		bwTotCollection =totalCollection(prevMinDate , prevDate); 
		availBalance=openingBalance.subtract(bwTotCollection);
		return availBalance;
	}

	private Timestamp getYesterday(Timestamp from, int day) {
	
		 Calendar cal = Calendar.getInstance();
		 cal.setTimeInMillis(from.getTime());
		 cal.add (Calendar.DATE, -day);		 
		 return new Timestamp(cal.getTime().getTime()); 
		
	}

	private boolean InBetweenRange(Timestamp date) 
	{  
		if(date.compareTo(p_DateFrom) == 0)
			return true;
		else if(date.compareTo(p_DateTo) == 0)
			return true;		
		else if(date.compareTo(p_DateFrom) >0  && date.compareTo(p_DateTo) < 0){
			return true;
		}
		return false; 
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
	      " and (ii.dateacct::date between '"+p_DateFrom+"' and '"+p_DateTo+"' ) "+ 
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
		BigDecimal t_dayBalance = Env.ZERO;
	    Timestamp nextDate = null;	    
        Vector v= new Vector();
        v.add(opening);   //Balance
        v.add(Env.ZERO); //Commission
        v.add(Env.ZERO); //Available to get Commission in future
	    map.put(minDateInvoiced,v ); 
		t_Date = minDateInvoiced;
		for(int i=0;i<(duration);i++) 
		{  		 
		  nextDate = getTomorow(t_Date);			
		  t_dayBalance = oneOpeningBalance("<=" , nextDate);  
		  balance = t_dayBalance;
		  Vector p = new Vector();
		  p.add(balance);	
		  p.add(Env.ZERO); //Commission
	      p.add(Env.ZERO); //Available to get Commission in future
		  map.put(nextDate, p);
		  t_Date =  nextDate;  
		}
	}


/*	
	private BigDecimal OwnOpeningBalance(String op, Timestamp Date, Timestamp Date1) {
		String sql = null;
		BigDecimal openSales = Env.ZERO;
		PreparedStatement pstmt1=null;
		ResultSet rs1=null;
		ArrayList Paymentdata =new ArrayList();
		BigDecimal OwnPayment = Env.ZERO;
		BigDecimal RemainingAmt = Env.ZERO;
		
		sql = " Select coalesce(sum(coalesce(CASE when lower(dt.name) not like '%ar credit memo' then ii.grandtotal else 0 END,0)),0) as grandtotal "+
	      " from" +
	      " c_invoice ii " +
	      " join c_doctype dt on(ii.c_doctype_id = dt.c_doctype_id) " +
	      " where " +
	      " ii.issotrx = 'Y' " +
	      " and ii.c_bpartner_id =  '"+p_C_BPartner_ID+"' and ii.c_activity_id = '"+p_C_Activity_ID+"' " +
	      " and ii.docstatus in('CO','CL') " +
	      " and ii.dateinvoiced "+op+" '"+Date1+"' "+
	      "" ;
		openSales  = getSQLValueBD(sql);
		
		sql = " (Select coalesce(sum(coalesce(CASE when lower(dt.name) like '%ar credit memo'" +
			  " then ii.grandtotal else 0 END,0)),0) as grandtotal " +
			  " from c_invoice ii" +
			  " join c_doctype dt on(ii.c_doctype_id = dt.c_doctype_id)"+
			  " where " +
	          " ii.issotrx = 'Y' " +
	          " and ii.c_bpartner_id =  '"+p_C_BPartner_ID+"' and ii.c_activity_id = '"+p_C_Activity_ID+"' " +
	          " and ii.docstatus in('CO','CL') " +
	          " and ii.dateinvoiced "+op+" '"+Date+"' "+
	          " group by dateinvoiced"+
	          " order by dateinvoiced)"+
	          " union"+
	          " (select coalesce(sum(CASE when lower(dt.name) not like '%ar credit memo' " +
	          " then pay.payamt else pay.payamt*-1 END),0) as grandtotal, " +
	          " case when c_bp_bankaccount_id is not null then 'own'" +
	          " else 'payment' end as status" +
			  " from" +
			  " c_payment pay "+
			  " join c_doctype dt on(pay.c_doctype_id = dt.c_doctype_id) " +
			  " where " +
			  " pay.c_bpartner_id = '"+p_C_BPartner_ID+"' and pay.c_activity_id =  '"+p_C_Activity_ID+"' " +
			  " and pay.docstatus in('CO','CL') " +
			  " and (case when datedeposit is null then pay.datetrx  "+op+" '"+Date+"' " +
			  " when pay.datedeposit <=  pay.datetrx then pay.datedeposit "+op+" '"+Date+"' " +
			  " else pay.datetrx "+op+" '"+Date+"' end " +
			  " ) " +
			  " group by c_bp_bankaccount_id,datetrx"+
			  " order by datetrx)"+
			  " union"+
			  " (select cs.dateacct as pay_date," +
			  " coalesce(sum(cl.amount ),0) as grandtotal,'payment' as status" +
			  " from c_cashline cl" +
			  " join c_cash cs on(cl.c_cash_id = cs.c_cash_id)" +
			  " join c_invoice inv on(cl.c_invoice_id = inv.c_invoice_id)" +
			  " where  cl.c_invoice_id is not NULL   and cs.docstatus in('CO','CL')" +
			  " and inv.c_bpartner_id = '"+p_C_BPartner_ID+"' and inv.c_activity_id =  '"+p_C_Activity_ID+"' " +
		  	  " and cs.dateacct "+op+" '"+Date+"' " +
		  	  " group by cs.dateacct" +
		  	  " order by cs.dateacct)" +
		  	  " order by pay_date,status "+	  
			  " ";
		
		OwnPayment  = getSQLValueBD(sql);
		BigDecimal ownOpening=OwnPayment.subtract(openSales);
		
		
		return ownOpening;
	}
	
	*/
	
	
	
	
	
		
	private ArrayList OwnOpeningBalance(String op, Timestamp Date, Timestamp Date1) {
	
		String sql = null;
		BigDecimal openSales = Env.ZERO;
		PreparedStatement pstmt1=null;
		ResultSet rs1=null;
		ArrayList Paymentdata =new ArrayList();
		BigDecimal OwnPayment = Env.ZERO;
		BigDecimal RemainingAmt = Env.ZERO;
		
		sql = " Select coalesce(sum(coalesce(CASE when lower(dt.name) not like '%ar credit memo' then ii.grandtotal else 0 END,0)),0) as grandtotal "+
	      " from" +
	      " c_invoice ii " +
	      " join c_doctype dt on(ii.c_doctype_id = dt.c_doctype_id) " +
	      " where " +
	      " ii.issotrx = 'Y' " +
	      " and ii.c_bpartner_id =  '"+p_C_BPartner_ID+"' and ii.c_activity_id = '"+p_C_Activity_ID+"' " +
	      " and ii.docstatus in('CO','CL') " +
	      " and ii.dateacct::date "+op+" '"+Date1+"' "+
	      "" ;
		openSales  = getSQLValueBD(sql);
		
		sql = " (Select dateacct::date as pay_date," +
			  " coalesce(sum(coalesce(CASE when lower(dt.name) like '%ar credit memo'" +
			  " then ii.grandtotal else 0 END,0)),0) as grandtotal,'own' as status" +
			  " from c_invoice ii" +
			  " join c_doctype dt on(ii.c_doctype_id = dt.c_doctype_id)"+
			  " where " +
	          " ii.issotrx = 'Y' " +
	          " and ii.c_bpartner_id =  '"+p_C_BPartner_ID+"' and ii.c_activity_id = '"+p_C_Activity_ID+"' " +
	          " and ii.docstatus in('CO','CL') " +
	          " and ii.dateacct::date "+op+" '"+Date+"' "+
	          " group by dateacct::date"+
	          " order by dateacct::date)"+
	          " union all"+
	          " (select datetrx as pay_date," +
	          " coalesce(sum(CASE when lower(dt.name) not like '%ar credit memo' " +
	          " then pay.payamt else pay.payamt*-1 END),0) as grandtotal, " +
	          " case when c_bp_bankaccount_id is not null then 'own'" +
	          " else 'payment' end as status" +
			  " from" +
			  " c_payment pay "+
			  " join c_doctype dt on(pay.c_doctype_id = dt.c_doctype_id) " +
			  " where " +
			  " pay.c_bpartner_id = '"+p_C_BPartner_ID+"' and pay.c_activity_id =  '"+p_C_Activity_ID+"' " +
			  " and pay.docstatus in('CO','CL') " +
			  " and (case when datedeposit is null then pay.datetrx  "+op+" '"+Date+"' " +
			  " when pay.datedeposit <=  pay.datetrx then pay.datedeposit "+op+" '"+Date+"' " +
			  " else pay.datetrx "+op+" '"+Date+"' end " +
			  " ) " +
			  " group by c_bp_bankaccount_id,datetrx"+
			  " order by datetrx)"+
			  " union all"+
			  " (select cs.dateacct as pay_date," +
			  " coalesce(sum(cl.amount ),0) as grandtotal,'payment' as status" +
			  " from c_cashline cl" +
			  " join c_cash cs on(cl.c_cash_id = cs.c_cash_id)" +
			  " join c_invoice inv on(cl.c_invoice_id = inv.c_invoice_id)" +
			  " where  cl.c_invoice_id is not NULL   and cs.docstatus in('CO','CL')" +
			  " and inv.c_bpartner_id = '"+p_C_BPartner_ID+"' and inv.c_activity_id =  '"+p_C_Activity_ID+"' " +
		  	  " and cs.dateacct "+op+" '"+Date+"' " +
		  	  " group by cs.dateacct" +
		  	  " order by cs.dateacct)" +
		  	  " order by pay_date,status "+	  
			  " ";
		
		try {
			pstmt1 = DB.prepareStatement(sql, null);			
			rs1 = pstmt1.executeQuery();
			while(rs1.next())
			{
				if(rs1.getBigDecimal(2).compareTo(Env.ZERO)==1)
				{
					Vector<Object> line = new Vector<Object>();
					line.add(rs1.getDate(1));
					line.add(rs1.getBigDecimal(2));
					line.add(rs1.getString(3));
					Paymentdata.add(line);
				}
			}
		} 
		catch (SQLException e) {			
				e.printStackTrace();
		}
		finally{
			DB.close(rs1 , pstmt1);
			rs1 = null;pstmt1 = null;
		}
		
		if(Paymentdata.size()>0)
		{
			for(int i = 0;i<Paymentdata.size();i++)
			{
				
				Vector v=(Vector)Paymentdata.get(i);
				BigDecimal PaymentAmt = (BigDecimal)v.get(1);
				String status = (String)v.get(2);
				Date PayDate = (Date)v.get(0);
		
				if(openSales.compareTo(Env.ZERO) == 1 && PaymentAmt.compareTo(Env.ZERO) == 1)
				{
					if(openSales.compareTo(PaymentAmt) == 1)
					{
						openSales = openSales.subtract(PaymentAmt);
					}
					else
					{
						RemainingAmt = PaymentAmt.subtract(openSales);
						PaymentAmt = RemainingAmt;
						openSales = Env.ZERO;
						
						Vector<Object> line1 = new Vector<Object>();
						line1.add(PayDate);
						line1.add(PaymentAmt);
						line1.add(status);
						
						SortedPaymentdata.add(line1);
					}
				}
				else
				{
					if(PaymentAmt.compareTo(Env.ZERO) == 1)
					{
						Vector<Object> line1 = new Vector<Object>();
						line1.add(PayDate);
						line1.add(PaymentAmt);
						line1.add(status);
						
						SortedPaymentdata.add(line1);
					}
				}
			}
		}
		return SortedPaymentdata;
	}

	
	private BigDecimal oneOpeningBalance(String op, Timestamp Date) 
	{
		String sql = null;
		BigDecimal openSales = Env.ZERO;
		BigDecimal openPay1 = Env.ZERO;
		BigDecimal openPay2 = Env.ZERO;
		BigDecimal cashOpenPay = Env.ZERO;
		BigDecimal opening = Env.ZERO;
        
		sql = " Select coalesce(sum(coalesce(CASE when lower(dt.name) not like '%ar credit memo' then ii.grandtotal else 0 END,0)),0) as grandtotal "+
		      " from" +
		      " c_invoice ii " +
		      " join c_doctype dt on(ii.c_doctype_id = dt.c_doctype_id) " +
		      " where " +
		      " ii.issotrx = 'Y' " +
		      " and ii.c_bpartner_id =  '"+p_C_BPartner_ID+"' and ii.c_activity_id = '"+p_C_Activity_ID+"' " +
		      " and ii.docstatus in('CO','CL') " +
		      " and ii.dateacct::date "+op+" '"+Date+"' "+
		      "" ;
		openSales  = getSQLValueBD(sql); 
		
		sql =  " Select coalesce(sum(coalesce(CASE when lower(dt.name) like '%ar credit memo' then ii.grandtotal else 0 END,0)),0) as grandtotal "+
	      	   " from" +
	           " c_invoice ii " +
	           " join c_doctype dt on(ii.c_doctype_id = dt.c_doctype_id) " +
	           " where " +
	           " ii.issotrx = 'Y' " +
	           " and ii.c_bpartner_id =  '"+p_C_BPartner_ID+"' and ii.c_activity_id = '"+p_C_Activity_ID+"' " +
	           " and ii.docstatus in('CO','CL') " +
	           " and ii.dateacct::date "+op+" '"+Date+"' "+
	           "" ;
		openPay1  = getSQLValueBD(sql); 
		
		sql = 	" select coalesce(sum(CASE when lower(dt.name) not like '%ar credit memo' then pay.payamt else pay.payamt*-1 END),0) "+
				" from" +
				" c_payment pay "+
				" join c_doctype dt on(pay.c_doctype_id = dt.c_doctype_id) " +
				" where " +
				" pay.c_bpartner_id = '"+p_C_BPartner_ID+"' and pay.c_activity_id =  '"+p_C_Activity_ID+"' " +
				" and pay.docstatus in('CO','CL') " +
				" and (case when datedeposit is null then pay.datetrx  "+op+" '"+Date+"' " +
				" when pay.datedeposit <=  pay.datetrx then pay.datedeposit "+op+" '"+Date+"' " +
				" else pay.datetrx "+op+" '"+Date+"' end " +
				" )"+
				"" ;
		openPay2 = getSQLValueBD(sql);
		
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
		
		opening = (openPay1.add(openPay2).add(cashOpenPay)).subtract(openSales); 
		sql = null;
		return opening; 
	}
	
	private BigDecimal owntotalCollection(Timestamp from, Timestamp to) {
		
		String sql = null;
		BigDecimal collection2 = Env.ZERO;
		
		sql = 	" select coalesce(sum(CASE when lower(dt.name) not like '%ar credit memo' then pay.payamt else pay.payamt*-1 END),0) "+
		" from" +
		" c_payment pay "+
		" join c_doctype dt on(pay.c_doctype_id = dt.c_doctype_id) " +
		" where " +
		" pay.c_bpartner_id = '"+p_C_BPartner_ID+"' and pay.c_activity_id =  '"+p_C_Activity_ID+"' " +
		" and pay.docstatus in('CO','CL') " +
		" and pay.datetrx   between '"+from+"' and '"+to+"' " +
		" and c_bp_bankaccount_id is not null "+
		"" ;
		collection2 = getSQLValueBD(sql);
		
		sql = null;
		return collection2;
	}

	
	private BigDecimal totalCollection(Timestamp from, Timestamp to) {
		String sql = null;
		BigDecimal collection1 = Env.ZERO;
		BigDecimal collection2 = Env.ZERO;
		BigDecimal collection3 = Env.ZERO;
		BigDecimal totalCollection = Env.ZERO;
        
		sql = " Select coalesce(sum(coalesce(CASE when lower(dt.name) like '%ar credit memo' then ii.grandtotal else 0 END,0)),0) as grandtotal "+
	      " from" +
	      " c_invoice ii " +
	      " join c_doctype dt on(ii.c_doctype_id = dt.c_doctype_id) " +
	      " where " +
	      " ii.issotrx = 'Y' " +
	      " and ii.c_bpartner_id =  '"+p_C_BPartner_ID+"' and ii.c_activity_id = '"+p_C_Activity_ID+"' " +
	      " and ii.docstatus in('CO','CL') " +
	      " and ii.dateacct::date  between '"+from+"' and '"+to+"' "+
	      "" ;
		collection1  = getSQLValueBD(sql); 
		
		sql = 	" select coalesce(sum(CASE when lower(dt.name) not like '%ar credit memo' then pay.payamt else pay.payamt*-1 END),0) "+
				" from" +
				" c_payment pay "+
				" join c_doctype dt on(pay.c_doctype_id = dt.c_doctype_id) " +
				" where " +
				" pay.c_bpartner_id = '"+p_C_BPartner_ID+"' and pay.c_activity_id =  '"+p_C_Activity_ID+"' " +
				" and pay.docstatus in('CO','CL') and " +
				"(case when datedeposit is null then pay.datetrx  between '"+from+"' and '"+to+"' " +
				" when pay.datedeposit <=  pay.datetrx then pay.datedeposit between '"+from+"' and '"+to+"' " +
				" else pay.datetrx between '"+from+"' and '"+to+"' end " +
				" )"+
				"" ;
		collection2 = getSQLValueBD(sql);
		
		sql = 	"  select coalesce(sum(cl.amount ),0) "+
	      	  	" from" +
	      	  	" c_cashline cl "+
	      	  	" join c_cash cs on(cl.c_cash_id = cs.c_cash_id) " +
	      	  	" join c_invoice inv on(cl.c_invoice_id = inv.c_invoice_id) "+
	      	  	" where " +
	      	  	" cl.c_invoice_id is not NULL  " +
	      	  	" and cs.docstatus in('CO','CL') " +
	      	  	" and inv.c_bpartner_id = '"+p_C_BPartner_ID+"' and inv.c_activity_id =  '"+p_C_Activity_ID+"' " +
		  		" and cs.dateacct  between '"+from+"' and '"+to+"' "+ 
		  		"";
		collection3 = getSQLValueBD(sql);  
		
		totalCollection = (collection1.add(collection2).add(collection3)); 
		sql = null;
		return totalCollection; 
 	}

	private void saveData(Timestamp date){
		if(InBetweenRange(date)) 
		{   
			Vector v = map.get(date);
			available = (BigDecimal)v.get(0);
		 	StringBuffer sb = new StringBuffer (s_insert);
			sb.append("Values ").append("(");
			sb.append(getAD_PInstance_ID()).append(",");
			sb.append(DocumentNo).append(",").append("'"+date+"'").append(",");
			sb.append(getAD_Client_ID()).append(",").append(AD_Org_ID);
			sb.append(", SysDate,").append(getAD_User_ID()).append(",SysDate,").append(getAD_User_ID()).append(",");
			sb.append(M_Product_ID).append(",");
			sb.append(qty).append(",");
			sb.append(price).append(",");
			sb.append(totalLineAmt).append(",");
			sb.append(commission).append(",");
			sb.append(available).append(",");
			sb.append(p_C_BP_Group_ID).append(",");
			sb.append(p_C_BPartner_ID).append(",");
			sb.append(p_C_Activity_ID).append(",");
			sb.append(minBalance).append(",");     
			sb.append("'"+p_DateFrom+"'").append(",");     
			sb.append("'"+p_DateTo+"'").append(",");     
			sb.append(daysOnCommission); 	     	
			sb.append(")"); 
			System.out.println("sql="+sb);
			int no = DB.executeUpdate(sb.toString(), get_TrxName());
			log.fine("Report Lines = " + no);						
		  }	 
		}

	private BigDecimal getSQLValueBD(String sql) {
		
		BigDecimal retValue = Env.ZERO;
		PreparedStatement pstmt1=null;
		ResultSet rs1=null;
		try {
			pstmt1 = DB.prepareStatement(sql, get_TrxName());			
			rs1 = pstmt1.executeQuery();
			while(rs1.next())
			{
				retValue = rs1.getBigDecimal(1);
			}
		} catch (SQLException e) {			
			e.printStackTrace();
		}
		finally{
			DB.close(rs1 , pstmt1);
			rs1 = null;pstmt1 = null;
		}
		return retValue;
	}

	private Timestamp getTomorow(Timestamp t_Date) 
	{		
		 Calendar cal = Calendar.getInstance();
		 cal.setTimeInMillis(t_Date.getTime());
		 cal.add (Calendar.DATE, 1);		
		 return new Timestamp(cal.getTime().getTime()); 		
 	}

	private void prepareStartEndDate() 
	{ 
		String sql =" SELECT cast(extract(day from(DATE '"+p_DateTo+"' - DATE '"+minDateInvoiced+"')) as int) as duration" ;	
		try {
			pstmt = DB.prepareStatement(sql, null); 
			rs = pstmt.executeQuery();
			while(rs.next())
			{
				duration = rs.getInt(1); 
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
	
	
	
	private void populateOwnDayBalance(BigDecimal opening) 
	{
		BigDecimal t_dayBalance = Env.ZERO;
	    Timestamp nextDate = null;	    
        Vector v= new Vector();
        v.add(opening);   //Balance
        v.add(Env.ZERO); //Commission
        v.add(Env.ZERO); //Available to get Commission in future
	    map.put(minDateInvoiced,v ); 
		t_Date = minDateInvoiced;
		for(int i=0;i<(duration);i++) 
		{  		 
		  nextDate = getTomorow(t_Date);			
		  t_dayBalance = oneOpeningBalance("<=" , nextDate);  
		  balance = t_dayBalance;
		  Vector p = new Vector();
		  p.add(balance);	
		  p.add(Env.ZERO); //Commission
	      p.add(Env.ZERO); //Available to get Commission in future
		  map.put(nextDate, p);
		  t_Date =  nextDate;  
		}
	}

}
