/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                        *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
//import java.util.SortedSet;
import java.util.TreeMap;
import java.util.Vector;
import java.util.logging.Level;

//import org.compiere.acct.Doc;
//import org.compiere.acct.Doc_Payment;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MPInstance;
import org.compiere.model.MPaySelectionCheck;
import org.compiere.model.MPaySelectionLine;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MProcess;
import org.compiere.model.MRole;
import org.compiere.model.X_C_MatchPayment;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
//import org.compiere.model.X_m_salesdiscountline;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;

//import com.sun.org.apache.xalan.internal.xsltc.compiler.util.MultiHashtable;

/**
 *	Automatic Allocation Process
 *	
 *  @author Jorg Janke
 *  @version $Id: AllocationAuto.java,v 1.2 2006/07/30 00:51:01 jjanke Exp $
 *  Last Update 30-12-12 on line 1441,1442
 *  Modified by shyamal on 13-11-12
 *  try catch finally and object match(where the get object is invoice or payment type) 
 */
public class AllocationAuto extends SvrProcess
{
	BigDecimal ignoredAmount=new BigDecimal(0.01);
	int clientID=-1;
	/**	BP Group					*/
	private int			p_C_BP_Group_ID = 0;
	/** BPartner					*/
	private int			p_C_BPartner_ID = 0;
	private int			p_AD_Org_ID = 0;
//	private int	 p_C_BPartner_ID = 1000092;
	/** Allocate Oldest Setting		*/
	private boolean		p_AllocateOldest = true;
	/** Only AP/AR Transactions		*/
	private String		p_APAR = "A";
	
	private static String	ONLY_AP = "P";
	private static String	ONLY_AR = "R";
	
	/**	Payments				*/
///	private MPayment[] 		m_payments = null;
	private MPayment[] 		m_payment = null;
	private MInvoice[] 		m_invoice = null;
	private Object[] 		m_payments = null;
	ArrayList<Object> l2=new ArrayList<Object>();
	ArrayList<Object> l3=new ArrayList<Object>();
	
	//private ArrayList	totpayList = new ArrayList(); // 29 jun 10

	/** Invoices				*/
	private Object[] 		m_invoices = null;
	//private MInvoice[] 		p_invoices = null;
	/**	Allocation				*/
	private MAllocationHdr	m_allocation = null;
	private Timestamp date1;
	private Timestamp date2;
	
	//Chick Layer
	private int p_C_Activity_ID = 0;

	/**	Allocation				*/
	private ArrayList	m_allocation_list = new ArrayList(); // 29 jun 10
	
	//==============Added by Shusmita on 11-04-2019 for transaction=======
	
	String errorInfo="@Error@";
	boolean isCommit=true; //==============Added by Shusmita on 2023-10-29

	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("dd1")) 
				date1 = (Timestamp)para[i].getParameter();
			else if (name.equals("dd2"))
				date2 = (Timestamp)para[i].getParameter();
			else if (name.equals("C_BP_Group_ID"))
				p_C_BP_Group_ID = para[i].getParameterAsInt();
			else if (name.equals("C_BPartner_ID"))
				p_C_BPartner_ID = para[i].getParameterAsInt();
			else if (name.equals("AllocateOldest"))
				p_AllocateOldest = "Y".equals(para[i].getParameter());
			else if (name.equals("APAR"))
				p_APAR = (String)para[i].getParameter();
			else if (name.equals("C_Activity_ID"))
				p_C_Activity_ID = para[i].getParameterAsInt();
			else if (name.equals("AD_Org_ID"))
				p_AD_Org_ID = para[i].getParameterAsInt();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
		clientID=Env.getAD_Client_ID(getCtx());
	}	//	prepare

	/**
	 * 	Process
	 *	@return message
	 *	@throws Exception
	 */
	String trxName="";
	Trx trx = null;
	protected String doIt() throws Exception
	{
		
		/// synchronous payroll processing by Shusmita on 2023-10-29
		/** Aug 2024
    	MPInstance instance = new MPInstance(getCtx(), getAD_PInstance_ID(), null);
    	MProcess    p = new MProcess(getCtx(), instance.getAD_Process_ID(), null);
		if(p.getValue().equals("C_Allocation_Auto")){
			String sql="select count(isprocessing) from AD_PInstance where AD_Process_ID="+p.getAD_Process_ID()+" and isprocessing='Y'";
			int isRunning=DB.getSQLValue(null,sql);
			if(isRunning>1){
				return "This process (C_Allocation_Auto) is being run by other user. please wait to finish the running process...";
			}
		}
		*/
		//==End by Shusmita
		// Rifat added 08 Aug 2024
		try {
			
			Trx[] trxs = Trx.getActiveTransactions();
			for (Trx trxrun : trxs)
			{
				if (trxrun != null && trxrun.isActive()) 
				{
					if(trxrun.getTrxName().contains("KFGAutoAllocation")){
						return "<font color=red>Error : This process (C_Allocation_Auto) is being run by other user. please wait to finish the running process...</font>";
					}
				}
			}
		} catch (Exception e) {
			return " process (C_Allocation_Auto) Error. "+e.getMessage();
		}
		try {
			trxName="KFGAutoAllocation";
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);		      	
	      	trx.start();
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else { // Transaction is not active
	      		String info= "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				//FDialog.info(m_WindowNo, form, info+"<br>"+"Receive Not Save");
				return info;
			}
	      	if (trx.isActive()) {

		      	
//				int x=matchPayment();
//				if(x==1)
//					return "";
				/**
				 * Rifat added for requested by shohorab vai
				 * Date 11 jan 2021
				 * Mail: Auto allocation
				 * 
				 */
				if(date2==null) {
					return "@Not Created@ # Date To Mandatory";
				}
				if (!MPeriod.isOpen(Env.getCtx(), date2, MDocType.DOCBASETYPE_PaymentAllocation))
				{
					return "Error : PeriodClosed ";
				}
				//rifat end
				
				log.info ("C_BP_Group_ID=" + p_C_BP_Group_ID 
					+ ", C_BPartner_ID=" + p_C_BPartner_ID 
					+ ", Oldest=" + p_AllocateOldest
					+ ", AP/AR=" + p_APAR);
				int countBP = 0;
				int countAlloc = 0;
				if (p_C_BPartner_ID != 0)
				{
					isCommit=true;
					countAlloc = allocateBP (p_C_BPartner_ID);
					if (countAlloc > 0) {
						if(isCommit!=false)
						{
							trx.commit();
						}
						else
						{
							try
							{
								trx.rollback();
							}
							catch(Exception e1)
							{
								System.out.println("trx Rollback Excep"+e1.getMessage());
							}
						}
						
						countBP++;
					}
				}
				else if (p_C_BP_Group_ID != 0)
				{
					String sql = "SELECT C_BPartner_ID FROM C_BPartner WHERE C_BP_Group_ID=? and C_BP_Group_ID not in(1000003) ORDER BY Value";
					PreparedStatement pstmt = null;
					ResultSet rs = null;
					try
					{
						pstmt = DB.prepareStatement (sql, get_TrxName());
						pstmt.setInt (1, p_C_BP_Group_ID);
						rs = pstmt.executeQuery ();
						while (rs.next ())
						{
							isCommit=true;
							int C_BPartner_ID = rs.getInt(1);
							int count = allocateBP (C_BPartner_ID);
							if (count > 0)
							{
								countBP++;
								if(isCommit!=false)
								{
									trx.commit();
									countAlloc += count;
								}
								else
								{
									try
									{
										trx.rollback();
									}
									catch(Exception e1)
									{
										System.out.println("trx Rollback Excep"+e1.getMessage());
									}
								}
							}
						}
					}
					catch (Exception e)
					{
						log.log(Level.SEVERE, sql, e);
					}
					finally
					{
						DB.close(rs, pstmt);
						rs = null; pstmt = null;
					}
				}
				else
				{
					String sql = "SELECT C_BPartner_ID FROM C_BPartner WHERE AD_Client_ID=? ORDER BY Value";
					PreparedStatement pstmt = null;
					ResultSet rs = null;
					try
					{
						pstmt = DB.prepareStatement (sql, get_TrxName());
						pstmt.setInt (1, Env.getAD_Client_ID(getCtx()));
						rs = pstmt.executeQuery ();
						while (rs.next ())
						{
							isCommit=true;
							int C_BPartner_ID = rs.getInt(1);
							int count = allocateBP (C_BPartner_ID);
							if (count > 0)
							{
								countBP++;
								
								if(isCommit!=false)
								{
									trx.commit();
									countAlloc += count;
								}
								else
								{
									try
									{
										trx.rollback();
									}
									catch(Exception e1)
									{
										System.out.println("trx Rollback Excep"+e1.getMessage());
									}
								}
							}
						}
		 			}
					catch (Exception e)
					{
						log.log(Level.SEVERE, sql, e);
					}
					finally
					{
						DB.close(rs, pstmt);
						rs = null; pstmt = null;
					}
				}
				
				/**
				 * Rifat blocked 08 Aug 2024
				 * 
				System.out.println("m_allocation_list::"+m_allocation_list);
				if(m_allocation_list !=null && m_allocation_list.size()>0)
				{
					for (int a = 0;  a< m_allocation_list.size(); a++)
					{
						int m_allocation_id=0;
						String m_allocation_id_str=(String)m_allocation_list.get(a);
						m_allocation_id=Integer.parseInt(m_allocation_id_str);
						try 
						{
					//		matchPayment(m_allocation_id);
						} catch (Exception e) 
						{
							System.out.println(""+e.getMessage());
							e.printStackTrace();
						}
					}
				}
				*/
				//Rifat end 08 Aug 2024
				return "@Created@ #" + countBP + "/" + countAlloc;
	      	}
	      	else {
	      		return "<font color=red> Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";
	      	}
		} catch (Exception e) {
			try
			{
				trx.rollback();
			}
			catch(Exception e1)
			{
				System.out.println("trx Rollback Excep"+e1.getMessage());
			}
			return "<br><font color=red>Error: C_Allocation_Auto Error. Please try again."
					+ "<br> Error: "+e.getMessage()+"</font>";
		}
		finally
		   {
			   if(trx != null) 
				   trx.close();
			   trx=null;
		   }
		// Rifat end 08 Aug 2024
		//return "";

	}	//	doIt
	
	/**
	 * 	Allocate BP
	 *	@param C_BPartner_ID
	 *	@return number of allocations
	 *	Changed by Shusmita on 11-04-2019 for Transaction Handling
	 */
	private int allocateBP (int C_BPartner_ID) throws Exception
	{
		int count=0;

				getPayments(C_BPartner_ID);
	    		getInvoices(C_BPartner_ID);
	    		log.info ("(1) - C_BPartner_ID=" + C_BPartner_ID 
	    			+ " - #Payments=" + m_payments.length + ", #Invoices=" + m_invoices.length);
	    		if (m_payments.length + m_invoices.length < 2){
	    			return 0;
	    		}

	    		//	Payment Info - Invoice or Pay Selection
	    		
	    	/*
	    	 *Code block by shyamal 	
	    	 */
	    	/*	int count = allocateBPPaymentWithInfo();
	    		if (count != 0)
	    		{
	    			getPayments(C_BPartner_ID);		//	for next
	    			getInvoices(C_BPartner_ID);
	    			log.info ("(2) - C_BPartner_ID=" + C_BPartner_ID 
	    				+ " - #Payments=" + m_payments.length + ", #Invoices=" + m_invoices.length);
	    			if (m_payments.length + m_invoices.length < 2)
	    				return count;
	    		}
	    	*/			
	    		//	All
	    			int newCount = allocateBPartnerAll();
		    		if (newCount != 0)
		    		{
		    			count += newCount;
		    			getPayments(C_BPartner_ID);		//	for next
		    			getInvoices(C_BPartner_ID);
		    			//processAllocation();
		    			if(!processAllocation()){
		    				isCommit=false; //===Added by Shusmita on 2023-10-29
					    	errorInfo = errorInfo+" payment can not be updated."+C_BPartner_ID;	
		    			}
		
		    			log.info ("(3) - C_BPartner_ID=" + C_BPartner_ID 
		    				+ " - #Payments=" + m_payments.length + ", #Invoices=" + m_invoices.length);
		    			if (m_payments.length + m_invoices.length < 2){
		    				count= count;
		    				
		    			}
		    		}
		    		//code blocked by Muntasim
		    		
	//	    		//	One:One
	//	    		newCount = allocateBPOneToOne();
	//	    		if (newCount != 0)
	//	    		{
	//	    			count += newCount;
	//	    			getPayments(C_BPartner_ID);		//	for next
	//	    			getInvoices(C_BPartner_ID);
	//	    			processAllocation();
	//	    			log.info ("(4) - C_BPartner_ID=" + C_BPartner_ID 
	//	    				+ " - #Payments=" + m_payments.length + ", #Invoices=" + m_invoices.length);
	//	    			if (m_payments.length + m_invoices.length < 2)
	//	    				return count;
	//	    		}
	
		    		//	Oldest First
			    		if (p_AllocateOldest)
			    		{
			    			newCount = allocateBPOldestFirst();
			    			if (newCount != 0)
			    			{
			    				count += newCount;
			    				getPayments(C_BPartner_ID);		//	for next
			    				getInvoices(C_BPartner_ID);
			    				//processAllocation();
				    			if(!processAllocation()){
				    				isCommit=false; //===Added by Shusmita on 2023-10-29
									errorInfo = errorInfo+" payment can not be updated."+C_BPartner_ID;	
				    			}
			    				log.info ("(5) - C_BPartner_ID=" + C_BPartner_ID 
			    					+ " - #Payments=" + m_payments.length + ", #Invoices=" + m_invoices.length);
			    				if (m_payments.length + m_invoices.length < 2){
			    					count= count;
			    				}
			    			}
			    		}
	    		//	Other, e.g.
	    		//	Allocation if "close" % and $
	      
		return count;
	}	//	alloc
	
	/**
	 * 	Get Payments of BP
	 *	@param C_BPartner_ID id
	 *	@return unallocated payments
	 * 	by shyamal This method return all payments and CreditMemo type invoice and return type will common as Object
	 *  at the time of data processing this object will wheather  it is invoice or payment type
	 */
///	private MPayment[] getPayments (int C_BPartner_ID)
	private Object[] getPayments (int C_BPartner_ID)
	{
		ArrayList<Object> listf = new ArrayList<Object>();
		//MultiHashtable list=new MultiHashtable();
		MultiTreeMap list=new MultiTreeMap();
		String sql = "SELECT * FROM C_Payment "
			+ " WHERE IsAllocated='N' AND Processed='Y' AND dateacct <='"+date2+"'  AND C_BPartner_ID=? and docstatus in('CO','CL')"   //<='"+date2+"'
			+ " AND IsPrepayment='N' AND C_Charge_ID IS NULL and payamt>0 and C_BPartner_id not in(select C_BPartner_id from C_BPartner where c_BP_Group_id in(1000003)) "
			+ " and ad_org_id in(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
	    	+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+p_AD_Org_ID+" "
	        + " UNION "
	        + " SELECT org.ad_org_id, org.parent_org_id "
	        + " FROM included_ad_orginfo orgr, ad_orginfo org "
	        + " WHERE orgr.ad_org_id = org.parent_org_id) "
	        + " SELECT ad_org_id "
	        + " FROM included_ad_orginfo)";
		if (ONLY_AP.equals(p_APAR))
			sql += "AND IsReceipt='N' ";
		else if (ONLY_AR.equals(p_APAR))
			sql += "AND IsReceipt='Y' ";
		sql += getOrgAccess("C_Payment");
		sql += "ORDER BY DateTrx";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try 
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			pstmt.setInt (1, C_BPartner_ID);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				MPayment payment = new MPayment (getCtx(), rs, get_TrxName());
				BigDecimal allocated = payment.getAllocatedAmt();
				if(allocated==null) allocated=Env.ZERO; //shyamal on 13-04-22
				//added by shyamal on 02-03-16: fraction valuse less than 0.01 (one paisa) will not consider
				BigDecimal smallDiffOrAllocateMore=((payment.getPayAmt().abs()).subtract(allocated.abs())); 
				
				///if (allocated != null && allocated.compareTo(payment.getPayAmt()) == 0)
				if (allocated != null && ((allocated.compareTo(payment.getPayAmt()) == 0)) || smallDiffOrAllocateMore.compareTo(ignoredAmount)==-1)
				{
					payment.setIsAllocated(true);
					//payment.save();
					if(!payment.save()){
				    	errorInfo = errorInfo+" payment can not be updated."+payment.getC_BPartner_ID();					
					}
				}
				else
				
			list.put((payment.getDateTrx()),(Object)payment);
					
			}
 		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		} 
	////////////////////////code added by shyamal////////
		String sql1 = "SELECT * FROM C_Invoice "
			+ "WHERE IsPaid='N' AND Processed='Y' AND dateacct <='"+date2+"'  AND C_BPartner_ID=? and C_BPartner_id not in(select C_BPartner_id from C_BPartner where c_BP_Group_id in(1000003)) " 
			+ "and c_doctype_id in(select c_doctype_id from c_doctype where (charat(docbasetype::character varying, 3)::text) = 'C' and ad_client_id="+clientID+") and docstatus in('CO','CL') "
			+ "and ad_org_id in(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
	        	+ "SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+p_AD_Org_ID+" "
	            + "UNION "
	            + "SELECT org.ad_org_id, org.parent_org_id "
	            + "FROM included_ad_orginfo orgr, ad_orginfo org "
	            + "WHERE orgr.ad_org_id = org.parent_org_id) "
	            + "SELECT ad_org_id "
	            + "FROM included_ad_orginfo)"  //date Range added by shyamal AND (dateacct between '"+date1+"' and '"+date2+"')  //and c_doctype_id=1000004
	            + " and grandtotal > 0 " //by ayesha @14Mar2024@ ARCrMemo negative in grandtotal, creating suspense balance issue
	            + " "; 
		if (ONLY_AP.equals(p_APAR))
			sql1 += "AND IsSOTrx='N' ";
		else if (ONLY_AR.equals(p_APAR))
			sql1 += "AND IsSOTrx='Y' ";
		sql1 += getOrgAccess("C_Invoice");
		sql1 += "ORDER BY DateInvoiced";
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		//System.out.println("Get:::invoiceSql"+sql);
		try
		{
			pstmt1 = DB.prepareStatement (sql1, get_TrxName());
			pstmt1.setInt (1, C_BPartner_ID);
			rs1 = pstmt1.executeQuery ();
			while (rs1.next ())
			{
				MInvoice invoice = new MInvoice (getCtx(), rs1, get_TrxName());
				
				//added by shyamal on 02-03-16: fraction valuse less than 1 will not consider
				BigDecimal smallDiffOrAllocateMore=((invoice.getGrandTotal().abs()).subtract(invoice.getAllocatedAmt().abs()));
				///if (invoice.getOpenAmt(true, null).signum() == 0)
				if ((invoice.getOpenAmt(true, null).signum() == 0) || smallDiffOrAllocateMore.compareTo(ignoredAmount)==-1)	
				{   System.out.print("Shyamal Invoice------------------"+invoice.getC_BPartner_ID());
					invoice.setIsPaid(true);
					//invoice.save();
					if(!invoice.save()){
				    	errorInfo = errorInfo+" Invoice can not be updated."+invoice.getC_BPartner_ID();					
					}
				}
				else
			list.put((invoice.getDateInvoiced()),(Object)invoice);
				
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql1, e);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
	////////////////shyamal////////////////
		 List l1= null;

	      Set set = list.entrySet();
	      Iterator i = set.iterator();
	      //Iterator i = list.keySet().iterator();
	      while(i.hasNext()) {
	         Map.Entry me = (Map.Entry)i.next();
	        l1=(List)list.get(me.getKey());
	         for(int j=0;j<l1.size();j++)
	         {
	        	 listf.add(l1.get(j));
	         }
	      }
		
		m_payments = new Object[listf.size ()];
		listf.toArray (m_payments);
		return m_payments;
	}	//	getPayments
	
	/**
	 * 	Get Invoices of BP
	 *	@param C_BPartner_ID id
	 *	@return unallocated Invoices
	 */
	//private MInvoice[] getInvoices (int C_BPartner_ID)
	private Object[] getInvoices (int C_BPartner_ID)
	{
		//ArrayList<MInvoice> list = new ArrayList<MInvoice>();
		ArrayList<Object> listf = new ArrayList<Object>();
		//MultiHashtable list=new MultiHashtable();
		MultiTreeMap list=new MultiTreeMap();
		String sql = "SELECT * FROM C_Invoice "
			+ "WHERE IsPaid='N' AND Processed='Y' AND dateacct <='"+date2+"'  AND C_BPartner_ID=? and C_BPartner_id not in(select C_BPartner_id from C_BPartner where c_BP_Group_id in(1000003)) "
			//+ " and c_doctype_id in(select c_doctype_id from c_doctype where (charat(docbasetype::character varying, 3)::text) != 'C' "
			+ " and (case when c_doctype_id in(select c_doctype_id from c_doctype where (charat(docbasetype::character varying, 3)::text) = 'C') "
			+ "		then  grandtotal < 0 else true end )" //by ayesha @14Mar2024@ ARCrMemo negative in grandtotal, creating suspense balance issue
			+ " and ad_client_id="+clientID+" and docstatus in('CO','CL') "
			+ "and ad_org_id in(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
	        	+ "SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+p_AD_Org_ID+" "
	            + "UNION "
	            + "SELECT org.ad_org_id, org.parent_org_id "
	            + "FROM included_ad_orginfo orgr, ad_orginfo org "
	            + "WHERE orgr.ad_org_id = org.parent_org_id) "
	            + "SELECT ad_org_id "
	            + "FROM included_ad_orginfo)";   //date Range added by shyamal AND (dateacct between '"+date1+"' and '"+date2+"')     between '2012-10-01' and '2012-11-05'
		if (ONLY_AP.equals(p_APAR))
			sql += "AND IsSOTrx='N' ";
		else if (ONLY_AR.equals(p_APAR))
			sql += "AND IsSOTrx='Y' ";
		//Asad
		sql += getOrgAccess("C_Invoice");
		//Asad END
		sql += "ORDER BY DateInvoiced";;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		System.out.println("Get:::invoiceSql"+sql);
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			pstmt.setInt (1, C_BPartner_ID);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				MInvoice invoice = new MInvoice (getCtx(), rs, get_TrxName());

				//added by shyamal on 02-03-16: fraction value less than 1 will not consider
				BigDecimal smallDiffOrAllocateMore=((invoice.getGrandTotal().abs()).subtract(invoice.getAllocatedAmt().abs()));
				///if (invoice.getOpenAmt(true, null).signum() == 0)
				if ((invoice.getOpenAmt(false, null).signum() == 0) || smallDiffOrAllocateMore.compareTo(ignoredAmount)==-1)	
				{
					invoice.setIsPaid(true);
					//invoice.save();
					if(!invoice.save()){
				    	errorInfo = errorInfo+" invoice can not be updated."+invoice.getC_BPartner_ID();					
					}
				}
				else
				///	list.add (invoice);
					list.put((invoice.getDateInvoiced()),(Object)invoice);
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}

		
	////////////////shyamal//////////////
		String sql1 = "SELECT * FROM C_Payment "
			+ " WHERE IsAllocated='N' AND Processed='Y' AND dateacct <='"+date2+"' AND C_BPartner_ID=? and docstatus in('CO','CL')"   //<='"+date2+"'
			+ " AND IsPrepayment='N' AND C_Charge_ID IS NULL and payamt<0 and C_BPartner_id not in(select C_BPartner_id from C_BPartner where c_BP_Group_id in(1000003)) "
			+ " and ad_org_id in(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
	    	+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+p_AD_Org_ID+" "
	        + " UNION "
	        + " SELECT org.ad_org_id, org.parent_org_id "
	        + " FROM included_ad_orginfo orgr, ad_orginfo org "
	        + " WHERE orgr.ad_org_id = org.parent_org_id) "
	        + " SELECT ad_org_id "
	        + " FROM included_ad_orginfo)";
		if (ONLY_AP.equals(p_APAR))
			//sql += "AND IsReceipt='N' ";//block Rifat
			sql1 += "AND IsReceipt='N' ";
		else if (ONLY_AR.equals(p_APAR))
			//sql += "AND IsReceipt='Y' ";//block Rifat
			sql1 += "AND IsReceipt='Y' ";
		//sql += getOrgAccess("C_Payment");//block Rifat
		//sql += "ORDER BY DateTrx";//block Rifat
		
		sql1 += getOrgAccess("C_Payment");
		sql1 += "ORDER BY DateTrx";
		PreparedStatement pstmt1 = null;
		ResultSet  rs1 = null;
		System.out.println("Get:::C_Paymentsql:::"+sql1);
		try 
		{
			pstmt1 = DB.prepareStatement (sql1, get_TrxName());
			pstmt1.setInt (1, C_BPartner_ID);
			rs1 = pstmt1.executeQuery ();
			while (rs1.next ())
			{
				MPayment payment = new MPayment (getCtx(), rs1, get_TrxName());
				BigDecimal allocated = payment.getAllocatedAmt(); 
				if(allocated==null) allocated=Env.ZERO; //shyamal on 13-04-22
				//added by shyamal on 02-03-16: fraction value less than 1 will not consider
				BigDecimal smallDiffOrAllocateMore=((payment.getPayAmt().abs()).subtract(allocated.abs())); 
				
				///if (allocated != null && allocated.compareTo(payment.getPayAmt()) == 0)
				if (allocated != null && ((allocated.compareTo(payment.getPayAmt()) == 0)) || smallDiffOrAllocateMore.compareTo(ignoredAmount)==-1)
				{
					payment.setIsAllocated(true);
					//payment.save();
					if(!payment.save()){
				    	errorInfo = errorInfo+" payment can not be updated."+payment.getC_BPartner_ID();					
					}
				}
				else
				
			list.put((payment.getDateTrx()),(Object)payment);
					
			}
 		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql1, e);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		} 
		
		 List l1= null;

	      Set set = list.entrySet();
	      Iterator i = set.iterator();
	      //Iterator i = list.keySet().iterator();
	      while(i.hasNext()) {
	         Map.Entry me = (Map.Entry)i.next();
	        l1=(List)list.get(me.getKey());
	         for(int j=0;j<l1.size();j++)
	         {
	        	 listf.add(l1.get(j));
	         }
	      }
		
		m_invoices = new Object[listf.size ()];
		listf.toArray (m_invoices);
		return m_invoices;
	}	//	getInvoices

	
	/**************************************************************************
	 * 	Allocate Individual Payments with payment references
	 *	@return number of allocations
	 */
	private int allocateBPPaymentWithInfo ()
	{
		int count = 0;
	//	BigDecimal availableAmt=Env.ZERO;
		//Object payment=new Object();
		//****	See if there is a direct link (Invoice or Pay Selection)
		for (int p = 0; p < m_payments.length; p++)
		{
			Object l=new ArrayList<Object>();
			l=m_payments[p];
			Exception e=null;
		try{
		if((MPayment)l instanceof MPayment)
			{
				MPayment payment = (MPayment) m_payments[p];
			if (payment.isAllocated())
				continue;
			BigDecimal allocatedAmt = payment.getAllocatedAmt();
			log.info(payment + ", Allocated=" + allocatedAmt);
			//**** Blocked by RifatHim
		//	if (allocatedAmt != null && allocatedAmt.signum() != 0)
		//		continue;
			BigDecimal availableAmt = payment.getPayAmt()
				.add(payment.getDiscountAmt())
				.add(payment.getWriteOffAmt())
				.add(payment.getOverUnderAmt());
			if (!payment.isReceipt())
				availableAmt = availableAmt.negate();
			log.fine("Available=" + availableAmt);
			
			if (payment.getC_Invoice_ID() != 0)
			{
				for (int i = 0; i < m_invoices.length; i++)
				{
					MInvoice invoice =(MInvoice) m_invoices[i];
					if (invoice.isPaid())
						continue;
				//	log.fine("allocateIndividualPayments - " + invoice);
					if (payment.getC_Invoice_ID() == invoice.getC_Invoice_ID())
					{
						if (payment.getC_Currency_ID() == invoice.getC_Currency_ID())
						{
							BigDecimal openAmt = invoice.getOpenAmt(true, null);
							if (!invoice.isSOTrx())
								openAmt = openAmt.negate();
							log.fine(invoice + ", Open=" + openAmt);
							//	With Discount, etc.
							if (availableAmt.compareTo(openAmt) == 0)
							{
								if (((MPayment)((Object) payment)).allocateIt())
								{
									addLog(0, payment.getDateAcct(), openAmt, payment.getDocumentNo() + " [1]");
									count++;
								}
								break;
							}
						}
						else	//	Mixed Currency
						{
						}
					}	//	invoice found
				}	//	for all invoices
			}	//	payment has invoice
			else	//	No direct invoice
			{
				MPaySelectionCheck psCheck = MPaySelectionCheck.getOfPayment(getCtx(), payment.getC_Payment_ID(), get_TrxName());
				if (psCheck == null)
					continue;
				//
				BigDecimal totalInvoice = Env.ZERO;
				MPaySelectionLine[] psLines = psCheck.getPaySelectionLines(false);
				for (int i = 0; i < psLines.length; i++)
				{
					MPaySelectionLine line = psLines[i];
					MInvoice invoice = line.getInvoice();
					if (payment.getC_Currency_ID() == invoice.getC_Currency_ID())
					{
						BigDecimal invoiceAmt = invoice.getOpenAmt(true, null);
						BigDecimal overUnder = line.getOpenAmt().subtract(line.getPayAmt())
							.subtract(line.getDiscountAmt()).subtract(line.getDifferenceAmt());
						invoiceAmt = invoiceAmt.subtract(line.getDiscountAmt())
							.subtract(line.getDifferenceAmt()).subtract(overUnder);
						if (!invoice.isSOTrx())
							invoiceAmt = invoiceAmt.negate();
						log.fine(invoice + ", Invoice=" + invoiceAmt);
						totalInvoice = totalInvoice.add(invoiceAmt);
					}
					else	//	Multi-Currency
					{
					}
				}
				if (availableAmt.compareTo(totalInvoice) == 0)
				{
					if (((MPayment)((Object) payment)).allocateIt())
					{
						addLog(0, payment.getDateAcct(), availableAmt, payment.getDocumentNo() + " [n]");
						count++;
					}
				}
			}
			}
		}
		catch (Exception e1) {
			// TODO: handle exception
			e=e1;
		}
		finally	{
			if(e!=null){
				MInvoice payment = (MInvoice) m_payments[p];
				if (payment.isPaid())
					continue;
			///	BigDecimal allocatedAmt = payment.getAllocatedAmt();
			///	log.info(payment + ", Allocated=" + allocatedAmt);
			///	if (allocatedAmt != null && allocatedAmt.signum() != 0)
			///		continue;
				BigDecimal availableAmt = payment.getOpenAmt(true,null);
				if (!payment.isSOTrx())
					availableAmt = availableAmt.negate();
				log.fine("Available=" + availableAmt);
				
				if (payment.getC_Invoice_ID() != 0)
				{
					for (int i = 0; i < m_invoices.length; i++)
					{
						MInvoice invoice =(MInvoice) m_invoices[i];
						if (invoice.isPaid())
							continue;
					//	log.fine("allocateIndividualPayments - " + invoice);
						if (payment.getC_Invoice_ID() == invoice.getC_Invoice_ID())
						{
							if (payment.getC_Currency_ID() == invoice.getC_Currency_ID())
							{
								BigDecimal openAmt = invoice.getOpenAmt(true, null);
								if (!invoice.isSOTrx())
									openAmt = openAmt.negate();
								log.fine(invoice + ", Open=" + openAmt);
								//	With Discount, etc.
								if (availableAmt.compareTo(openAmt) == 0)
								{
									if (((MPayment)((Object) payment)).allocateIt())
									{
										addLog(0, payment.getDateAcct(), openAmt, payment.getDocumentNo() + " [1]");
										count++;
									}
									break;
								}
							}
							else	//	Mixed Currency
							{
							}
						}	//	invoice found
					}	//	for all invoices
				}	//	payment has invoice
				else	//	No direct invoice
				{
					MPaySelectionCheck psCheck = MPaySelectionCheck.getOfPayment(getCtx(), payment.getC_Invoice_ID(), get_TrxName());
					if (psCheck == null)
						continue;
					//
					BigDecimal totalInvoice = Env.ZERO;
					MPaySelectionLine[] psLines = psCheck.getPaySelectionLines(false);
					for (int i = 0; i < psLines.length; i++)
					{
						MPaySelectionLine line = psLines[i];
						MInvoice invoice = line.getInvoice();
						if (payment.getC_Currency_ID() == invoice.getC_Currency_ID())
						{
							BigDecimal invoiceAmt = invoice.getOpenAmt(true, null);
							BigDecimal overUnder = line.getOpenAmt().subtract(line.getPayAmt())
								.subtract(line.getDiscountAmt()).subtract(line.getDifferenceAmt());
							invoiceAmt = invoiceAmt.subtract(line.getDiscountAmt())
								.subtract(line.getDifferenceAmt()).subtract(overUnder);
							if (!invoice.isSOTrx())
								invoiceAmt = invoiceAmt.negate();
							log.fine(invoice + ", Invoice=" + invoiceAmt);
							totalInvoice = totalInvoice.add(invoiceAmt);
						}
						else	//	Multi-Currency
						{
						}
					}
					if (availableAmt.compareTo(totalInvoice) == 0)
					{
						if (((MPayment)((Object) payment)).allocateIt())
						{
							addLog(0, payment.getDateAcct(), availableAmt, payment.getDocumentNo() + " [n]");
							count++;
						}
					}
				}
			}

		}
		}
		//****	See if there is a direct link
		
		return count;
	}	//	allocateIndividualPayments
	
	
	/**
	 * 	Allocate Payment:Invoice 1:1
	 *	@return allocations
	 */
	private int allocateBPOneToOne() throws Exception
	{
		int count = 0;
		for (int p = 0; p < m_payments.length; p++)
		{
			Object l=new ArrayList<Object>();
			l=m_payments[p];
			Exception e=null;
		try{
		if((MPayment)l instanceof MPayment)
			{      
				MPayment payment = (MPayment) m_payments[p];
			if (payment.isAllocated())
				continue;
			BigDecimal allocatedAmt = payment.getAllocatedAmt();
			log.info(payment + ", Allocated=" + allocatedAmt);
			
		//	if (allocatedAmt != null && allocatedAmt.signum() != 0)
		//		continue;
			BigDecimal availableAmt = payment.getPayAmt()
				.add(payment.getDiscountAmt())
				.add(payment.getWriteOffAmt())
				.add(payment.getOverUnderAmt());
			if (!payment.isReceipt())
				availableAmt = availableAmt.negate();
			log.fine("Available=" + availableAmt);
			for (int i = 0; i < m_invoices.length; i++)
			{
				MInvoice invoice =(MInvoice) m_invoices[i];
				if (invoice == null || invoice.isPaid())
					continue;
				if (payment.getC_Currency_ID() == invoice.getC_Currency_ID())
				{
					//	log.fine("allocateBPartnerAll - " + invoice);
					BigDecimal openAmt = invoice.getOpenAmt(true, null);
					if (!invoice.isSOTrx())
						openAmt = openAmt.negate();
					BigDecimal difference = availableAmt.subtract(openAmt).abs();
					log.fine(invoice + ", Open=" + openAmt + " - Difference=" + difference);
					if (difference.signum() == 0)
					{
						/**
						* Rifat BLOCKED for requested by shohorab vai
						 * Date 11 jan 2021
						 * Mail: Auto allocation
						Timestamp dateAcct = payment.getDateAcct();
						if (invoice.getDateAcct().after(dateAcct))
							dateAcct = invoice.getDateAcct();
						if (!createAllocation(payment.getC_Currency_ID(), "1:1 (" + availableAmt + ")", 
							dateAcct, availableAmt, null, null, null, 
							invoice.getC_BPartner_ID(), payment.getC_Payment_ID(), 
							invoice.getC_Invoice_ID(), invoice.getAD_Org_ID()))
							*/
						//rifat added
						if (!createAllocation(payment.getC_Currency_ID(), "1:1 (" + availableAmt + ")", 
								date2, availableAmt, null, null, null, 
								invoice.getC_BPartner_ID(), payment.getC_Payment_ID(), 
								invoice.getC_Invoice_ID(), invoice.getAD_Org_ID()))
							//rifat end
						{
							throw new AdempiereSystemError("Cannot create Allocation");
						}
						//processAllocation(); //blocked by Shusmita on 2023-10-29
						//===Added by Shusmita on 2023-10-29		
						if(!processAllocation()) {
							isCommit=false; 
						}			
						//===End
						count++;
						m_invoices[i] = null;		//	remove invoice
						m_payments[p] = null;
						payment = null;
						break;
					}
				}
				else	//	Multi-Currency
				{
				}
			}	//	for all invoices
			}
		}
		catch (Exception e1) {
			// TODO: handle exception
			e=e1;
		}
			 //((MInvoice)l instanceof MInvoice)
		finally	{
			if(e!=null){
			
				MInvoice payment = (MInvoice) m_payments[p];
					if (payment.isPaid())
						continue;
				BigDecimal allocatedAmt = payment.getAllocatedAmt();
				log.info(payment + ", Allocated=" + allocatedAmt);
				// if (allocatedAmt != null && allocatedAmt.signum() != 0)
				// 	continue;
				BigDecimal availableAmt = payment.getOpenAmt(true,null);
				if (!payment.isSOTrx())
					availableAmt = availableAmt.negate();
				log.fine("Available=" + availableAmt);
				for (int i = 0; i < m_invoices.length; i++)
				{
					MInvoice invoice =(MInvoice) m_invoices[i];
					if (invoice == null || invoice.isPaid())
						continue;
					if (payment.getC_Currency_ID() == invoice.getC_Currency_ID())
					{
						//	log.fine("allocateBPartnerAll - " + invoice);
						BigDecimal openAmt = invoice.getOpenAmt(true, null);
						if (!invoice.isSOTrx())
							openAmt = openAmt.negate();
						BigDecimal difference = availableAmt.subtract(openAmt).abs();
						log.fine(invoice + ", Open=" + openAmt + " - Difference=" + difference);
						if (difference.signum() == 0)
						{
							/**
							 * Rifat BLOCKED for requested by shohorab vai
							 * Date 11 jan 2021
							 * Mail: Auto allocation
							Timestamp dateAcct = payment.getDateAcct();
							if (invoice.getDateAcct().after(dateAcct))
								dateAcct = invoice.getDateAcct();
							if (!createAllocation(payment.getC_Currency_ID(), "1:1 (" + availableAmt + ")", 
								dateAcct, availableAmt, null, null, null, 
								invoice.getC_BPartner_ID(), payment.getC_Payment_ID(), 
								invoice.getC_Invoice_ID(), invoice.getAD_Org_ID()))
								*/
							//rifat added
							if (!createAllocation(payment.getC_Currency_ID(), "1:1 (" + availableAmt + ")", 
									date2, availableAmt, null, null, null, 
									invoice.getC_BPartner_ID(), payment.getC_Payment_ID(), 
									invoice.getC_Invoice_ID(), invoice.getAD_Org_ID()))
							{
								throw new AdempiereSystemError("Cannot create Allocation");
							}
							//processAllocation(); //===Blocked by Shusmiat on 2023-10-29
							//===Added by Shusmita on 2023-10-29
							if(!processAllocation()) {
									isCommit=false; 
							}			
							//===End
							count++;
							m_invoices[i] = null;		//	remove invoice
							m_payments[p] = null;
							payment = null;
							break;
						}
					}
					else	//	Multi-Currency
					{
					}
				}	//	for all invoices
				
			}
		}
		}//	for all payments
		return count;
	}	//	allocateOneToOne
	
	/**
	 * 	Allocate all Payments/Invoices using Accounting currency
	 *	@return allocations
	 *  shyamal: This method calculating total payment and total invoice If total payment and total invoice is equal then 
	 *  taking same amount from payment and invoice and allocating  
	 */
	private int allocateBPartnerAll() throws Exception
	{
		int C_Currency_ID = MClient.get(getCtx()).getC_Currency_ID();
		//Timestamp dateAcct = null; rifat blocked
	//	Total payment calculation
		BigDecimal totalPayments = Env.ZERO;
		for (int p = 0; p < m_payments.length; p++)
		{
			Object l=new ArrayList<Object>();
			l=m_payments[p];
			Exception e=null;
		try{
		if((MPayment)l instanceof MPayment)
			{
			MPayment payment = (MPayment) m_payments[p];
			if (payment.isAllocated())
				continue;
			BigDecimal allocatedAmt = payment.getAllocatedAmt();
			//**** Blocked by RifatHim
			// if (allocatedAmt != null && allocatedAmt.signum() != 0)   
			// 	continue;
			
			BigDecimal availableAmt = payment.getPayAmt()
				.add(payment.getDiscountAmt())
				.add(payment.getWriteOffAmt())
				.add(payment.getOverUnderAmt());
			//**** Added by RifatHim
			if (allocatedAmt != null) 
			{
				allocatedAmt = allocatedAmt.abs();	//	is absolute
				availableAmt = availableAmt.subtract(allocatedAmt);
			} 
			if (!payment.isReceipt())
				availableAmt = availableAmt.negate();
			//	Foreign currency
			if (payment.getC_Currency_ID() != C_Currency_ID)
				continue;
			/**
			 * Rifat BLOCKED for requested by shohorab vai
			 * Date 11 jan 2021
			 * Mail: Auto allocation
			//if (dateAcct == null || payment.getDateAcct().after(dateAcct)) 
			//	dateAcct = payment.getDateAcct();
			 * end rifat
			 */
			totalPayments = totalPayments.add(availableAmt); 
			}
		}
			
		catch (Exception e1) {
			// TODO: handle exception
			e=e1;
		}
			 // //Invoice with CreditMemo Commission is treated as Payment 
		finally	{
			if(e!=null){
		
				MInvoice payment = (MInvoice) m_payments[p];
				if (payment.isPaid())
					continue;
				BigDecimal availableAmt = payment.getOpenAmt(true, null).abs();       //abs()InsteadofST
				//	Foreign currency
				if (!payment.isSOTrx())
					availableAmt = availableAmt.negate();
				if (payment.getC_Currency_ID() != C_Currency_ID)
					continue;
				/**
				 * Rifat BLOCKED for requested by shohorab vai
				 * Date 11 jan 2021
				 * Mail: Auto allocation
				if (dateAcct == null || payment.getDateAcct().after(dateAcct))
					dateAcct = payment.getDateAcct();
					*///rifat end
				totalPayments = totalPayments.add(availableAmt); 
			}
		}
		}
		//	Total Invoice Calculation
		BigDecimal totalInvoices = Env.ZERO;
		for (int i = 0; i < m_invoices.length; i++)
		{
			Object l=new ArrayList<Object>();
			l=m_invoices[i];
			Exception e=null;
		try{
		if((MInvoice)l instanceof MInvoice)
			{
			MInvoice invoice =(MInvoice) m_invoices[i];
			if (invoice.isPaid())
				continue;
			BigDecimal openAmt = invoice.getOpenAmt(true, null);
			//System.out.println("i======  "+i+"     openAmt---------------"+openAmt);
			if (!invoice.isSOTrx())
				openAmt = openAmt.negate();
			//	Foreign currency
			if (invoice.getC_Currency_ID() != C_Currency_ID)
				continue;
			/**
			 * Rifat BLOCKED for requested by shohorab vai
			 * Date 11 jan 2021
			 * Mail: Auto allocation
			//if (dateAcct == null || invoice.getDateAcct().after(dateAcct))
			//	dateAcct = invoice.getDateAcct();
			*///rifat end
			totalInvoices = totalInvoices.add(openAmt);
			//System.out.println("i======  "+i+"     totalInvoicesinerrr---------------"+totalInvoices);
		}
		}
		catch (Exception e1) {
			// TODO: handle exception
			e=e1;
		}
			 //// -Ve Payment treated as invoice
		finally	{
			if(e!=null){

				MPayment invoice = (MPayment) m_invoices[i];
				if (invoice.isAllocated())
					continue;
				BigDecimal allocatedAmt = invoice.getAllocatedAmt();
				if(allocatedAmt!=null)
					allocatedAmt=allocatedAmt.abs();
				//**** Blocked by RifatHim
				//if (allocatedAmt != null && allocatedAmt.signum() != 0)
				//	continue;
				BigDecimal openAmt = invoice.getPayAmt().abs()
					.add(invoice.getDiscountAmt())
					.add(invoice.getWriteOffAmt())
					.add(invoice.getOverUnderAmt());
				//**** Added by RifatHim
				if (allocatedAmt != null ) 
				{
					allocatedAmt = allocatedAmt.abs();	//	is absolute
					openAmt = openAmt.subtract(allocatedAmt);
				} 	
				
				if (!invoice.isReceipt())
					openAmt = openAmt.negate();
				//	Foreign currency
				if (invoice.getC_Currency_ID() != C_Currency_ID)
					continue;
				/**
				 * Rifat BLOCKED for requested by shohorab vai
				 * Date 11 jan 2021
				 * Mail: Auto allocation
				//if (dateAcct == null || invoice.getDateAcct().after(dateAcct))
				//	dateAcct = invoice.getDateAcct();
				 *///rifat end
				 
				totalInvoices = totalInvoices.add(openAmt); 
				//System.out.println("i======  "+i+"     totalInvoices        outer---------------"+totalInvoices);
				
				}
			}
		}
		
		BigDecimal difference = totalInvoices.subtract(totalPayments);
		log.info("= Invoices=" + totalInvoices 
			+ " - Payments=" + totalPayments 
			+ " - Payments=" + totalPayments 
			+ " = Difference=" + difference);
		
		if (difference.signum() == 0)
		{
	//Total payment Allocation		
			for (int p = 0; p < m_payments.length; p++)
			{
				Object l=new ArrayList<Object>();
				l=m_payments[p];
				Exception e=null;
			try{
			if((MPayment)l instanceof MPayment)
				{
				MPayment payment = (MPayment) m_payments[p];
				if (payment.isAllocated())
					continue;
				BigDecimal allocatedAmt = payment.getAllocatedAmt();
				//**** Blocked by RifatHim
				//if (allocatedAmt != null && allocatedAmt.signum() != 0)
				//	continue;
				
				BigDecimal availableAmt = payment.getPayAmt()
					.add(payment.getDiscountAmt())
					.add(payment.getWriteOffAmt())
					.add(payment.getOverUnderAmt());
				//**** Blocked by RifatHim
				if (allocatedAmt != null ) 
				{
					allocatedAmt = allocatedAmt.abs();	//	is absolute
					availableAmt = availableAmt.subtract(allocatedAmt);
				} 
				
				if (!payment.isReceipt())
					availableAmt = availableAmt.negate();
				//	Foreign currency
				if (payment.getC_Currency_ID() != C_Currency_ID)
					continue;
				/**
				 * Rifat BLOCKED for requested by shohorab vai
				 * Date 11 jan 2021
				 * Mail: Auto allocation
				if (!createAllocation(C_Currency_ID, "BP All", 
					dateAcct, availableAmt, null, null, null, 
					payment.getC_BPartner_ID(), payment.getC_Payment_ID(), 0, payment.getAD_Org_ID()))
					*/
				if (!createAllocation(C_Currency_ID, "BP All", 
						date2, availableAmt, null, null, null, 
						payment.getC_BPartner_ID(), payment.getC_Payment_ID(), 0, payment.getAD_Org_ID()))
				{
			    	errorInfo = errorInfo+" Cannot create Allocation ."+payment.getC_BPartner_ID();
					throw new AdempiereSystemError("Cannot create Allocation");
				}
				}
			}
			catch (Exception e1) {
				// TODO: handle exception
				e=e1;
			}
				 //Invoice with CreditMemo Commission is treated as Payment 
			finally	{
				if(e!=null){
					MInvoice payment = (MInvoice) m_payments[p];
					if (payment.isPaid())
						continue;
					BigDecimal availableAmt = payment.getOpenAmt(true, null);
					//	Foreign currency
					if (!payment.isSOTrx())
						availableAmt = availableAmt.negate();
					if (payment.getC_Currency_ID() != C_Currency_ID)
						continue;
					/**
					 * Rifat BLOCKED for requested by shohorab vai
					 * Date 11 jan 2021
					 * Mail: Auto allocation
					if (!createAllocation(C_Currency_ID, "BP All", 
						dateAcct, availableAmt, null, null, null, 
						payment.getC_BPartner_ID(), payment.getC_Payment_ID(), payment.getC_Invoice_ID(), payment.getAD_Org_ID()))
					*/
					//rifat added
					if (!createAllocation(C_Currency_ID, "BP All", 
							date2, availableAmt, null, null, null, 
							payment.getC_BPartner_ID(), payment.getC_Payment_ID(), payment.getC_Invoice_ID(), payment.getAD_Org_ID()))
					{
				    	errorInfo = errorInfo+" Cannot create Allocation ."+payment.getC_BPartner_ID();
						throw new AdempiereSystemError("Cannot create Allocation");
					}
				  }
			   }
			 }	//	for all payments
	//Total invoice Allocation
		for (int i = 0; i < m_invoices.length; i++)
			{
				Object l=new ArrayList<Object>();
				l=m_invoices[i];
				Exception e=null;
			try{
			if((MInvoice)l instanceof MInvoice)
				{
				MInvoice invoice =(MInvoice) m_invoices[i];
				if (invoice.isPaid())
					continue;
				BigDecimal openAmt = invoice.getOpenAmt(true, null);
				if (!invoice.isSOTrx())
					openAmt = openAmt.negate();
				//	Foreign currency
				if (invoice.getC_Currency_ID() != C_Currency_ID)
					continue;
				/**
				 * Rifat BLOCKED for requested by shohorab vai
				 * Date 11 jan 2021
				 * Mail: Auto allocation
				if (!createAllocation(C_Currency_ID, "BP All", 
					dateAcct, openAmt, null, null, null, 
					invoice.getC_BPartner_ID(), 0, invoice.getC_Invoice_ID(), invoice.getAD_Org_ID()))
				*/
				//rifat added
				if (!createAllocation(C_Currency_ID, "BP All", 
						date2, openAmt, null, null, null, 
						invoice.getC_BPartner_ID(), 0, invoice.getC_Invoice_ID(), invoice.getAD_Org_ID()))
					
				{
			    	errorInfo = errorInfo+" Cannot create Allocation ."+invoice.getC_BPartner_ID();
					throw new AdempiereSystemError("Cannot create Allocation");
				}
			}	//	for all invoices
			}
			catch (Exception e1) {
				// TODO: handle exception
				e=e1;
			}
				 // -Ve Payment treated as invoice
			finally	{
				if(e!=null){

					MPayment invoice = (MPayment) m_invoices[i];
					if (invoice.isAllocated())
						continue;
					BigDecimal allocatedAmt = invoice.getAllocatedAmt();
					if(allocatedAmt!=null)
						allocatedAmt=allocatedAmt.abs();
					//**** Blocked by RifatHim
				//	if (allocatedAmt != null && allocatedAmt.signum() != 0)
				//		continue;
					BigDecimal openAmt = invoice.getPayAmt()
						.add(invoice.getDiscountAmt())
						.add(invoice.getWriteOffAmt())
						.add(invoice.getOverUnderAmt());
					if (allocatedAmt != null) 
					{
						allocatedAmt = allocatedAmt.abs();	//	is absolute
						openAmt = openAmt.abs().subtract(allocatedAmt);  ////	absolute added by shyamal
						openAmt = openAmt.negate();					//negete added by shyamal
					} 
						
					if (!invoice.isReceipt())
						openAmt = openAmt.negate();
					//	Foreign currency
					if (invoice.getC_Currency_ID() != C_Currency_ID)
						continue;
					/**
					 * Rifat BLOCKED for requested by shohorab vai
					 * Date 11 jan 2021
					 * Mail: Auto allocation
					if (!createAllocation(C_Currency_ID, "BP All", 
						dateAcct, openAmt, null, null, null, 
						invoice.getC_BPartner_ID(), invoice.getC_Payment_ID(), 0, invoice.getAD_Org_ID()))
					*/
					//rifat added
					if (!createAllocation(C_Currency_ID, "BP All", 
							date2, openAmt, null, null, null, 
							invoice.getC_BPartner_ID(), invoice.getC_Payment_ID(), 0, invoice.getAD_Org_ID()))
					{
				    	errorInfo = errorInfo+" Cannot create Allocation ."+invoice.getC_BPartner_ID();
						throw new AdempiereSystemError("Cannot create Allocation");
					}
				}
			}
		}	//	for all invoices
			if(!processAllocation()){				
				isCommit=false; //===Added by Shusmita on 2023-10-29	
		    	errorInfo = errorInfo+" Cannot Process Allocation .";
			}
			return 1;
		}	//	Difference OK
		
		return 0;
	}	//	allocateBPartnerAll

	
	/**
	 * 	Allocate Oldest First using Accounting currency
	 *	@return allocations
	 *  This method calculating total payment and total invoice If total payment and total invoice is not equal then 
	 *  taking same amount from payment and invoice and allocating Remaining amount is unallocated  
	 */
	private int allocateBPOldestFirst() throws Exception
	{   
		int C_Currency_ID = MClient.get(getCtx()).getC_Currency_ID();
		//Timestamp dateAcct = null;
		//int AD_Org_ID=0;
	/*	
	 * Payment Part Total Amount Calculation
	 */
		BigDecimal totalPayments = Env.ZERO;
		for (int p = 0; p < m_payments.length; p++)
		{
			Object l=new ArrayList<Object>();
			l=m_payments[p];
			Exception e=null;
		try{
		if((MPayment)l instanceof MPayment)
			{
			MPayment payment = (MPayment) m_payments[p];
			if (payment.isAllocated())
				continue;
			if (payment.getC_Currency_ID() != C_Currency_ID)
				continue;
			BigDecimal allocatedAmt = payment.getAllocatedAmt();
			log.info(payment + ", Allocated=" + allocatedAmt);
			BigDecimal availableAmt = payment.getPayAmt()
				.add(payment.getDiscountAmt())
				.add(payment.getWriteOffAmt())
				.add(payment.getOverUnderAmt());
			
			/*
			 *  Masud @ sysnova.com
			 *  Updated: 20-02-2012
			 *  Corrected issue: Payment amount is deducted from the Allocated amount. 
			 *  This becomes available amount for allocations of a Payment Document.  
			 */ 
			
			if (allocatedAmt != null) 
			{
				allocatedAmt = allocatedAmt.abs();	//	is absolute
				availableAmt = availableAmt.subtract(allocatedAmt);
			} 
			
			if (!payment.isReceipt())
				availableAmt = availableAmt.negate();
			log.fine("Available=" + availableAmt);
			System.out.println("Available=" + availableAmt);
			
			/**
			 * Rifat BLOCKED for requested by shohorab vai
			 * Date 11 jan 2021
			 * Mail: Auto allocation
			if (dateAcct == null || payment.getDateAcct().after(dateAcct))
				dateAcct = payment.getDateAcct();
				*///rifat end
			totalPayments = totalPayments.add(availableAmt); 
			}
		}
		catch (Exception e1) {
			// TODO: handle exception
			e=e1;
		}
			 //((MInvoice)l instanceof MInvoice)
             // Invoice treated as payment		
		finally	{
			if(e!=null){

				MInvoice payment = (MInvoice) m_payments[p];
				if (payment.isPaid())
					continue;
				if (payment.getC_Currency_ID() != C_Currency_ID)
					continue;
				BigDecimal availableAmt = payment.getOpenAmt(true,null).abs();  //instead of ST
				if (!payment.isSOTrx())
					availableAmt = availableAmt.negate();
				
				log.fine("Available=" + availableAmt);
				System.out.println("Available=" + availableAmt);
				/**
				 * Rifat BLOCKED for requested by shohorab vai
				 * Date 11 jan 2021
				 * Mail: Auto allocation
				if (dateAcct == null || payment.getDateAcct().after(dateAcct))
					dateAcct = payment.getDateAcct();
					*///rifat end
				totalPayments = totalPayments.add(availableAmt); 
			}
		}
		}
	
		/*	
		 * Invoice Part Total Amount Calculation
		 */
			
		BigDecimal totalInvoices = Env.ZERO;
		for (int i = 0; i < m_invoices.length; i++)
		{
			Object l=new ArrayList<Object>();
			l=m_invoices[i];
			Exception e=null;
		try{
			if((MInvoice)l instanceof MInvoice)
			{
		
			MInvoice invoice =(MInvoice) m_invoices[i];
			if (invoice.isPaid())
				continue;
			if (invoice.getC_Currency_ID() != C_Currency_ID)
				continue;
			BigDecimal openAmt = invoice.getOpenAmt(true, null);
			log.fine("" + invoice);
			//System.out.println("" + invoice);
			if (!invoice.isSOTrx())
				openAmt = openAmt.negate();
			//	Foreign currency
			log.fine("Open=" + openAmt);
			/**
			 * Rifat BLOCKED for requested by shohorab vai
			 * Date 11 jan 2021
			 * Mail: Auto allocation
			if (dateAcct == null || invoice.getDateAcct().after(dateAcct))
				dateAcct = invoice.getDateAcct();
				*///rifat added
			totalInvoices = totalInvoices.add(openAmt);
			}
		}
		catch (Exception e1) {
			// TODO: handle exception
			e=e1;
		}
	 // working with payment data which is treated as invoice
 		finally	{
			if(e!=null){

				MPayment invoice = (MPayment) m_invoices[i];
				if (invoice.isAllocated())
					continue;
				if (invoice.getC_Currency_ID() != C_Currency_ID)
					continue;
				BigDecimal allocatedAmt = invoice.getAllocatedAmt();
				if(allocatedAmt!=null)
					allocatedAmt=allocatedAmt.abs();
				log.info(invoice + ", Allocated=" + allocatedAmt);
				BigDecimal openAmt = invoice.getPayAmt().abs()			//abs added
					.add(invoice.getDiscountAmt())
					.add(invoice.getWriteOffAmt())
					.add(invoice.getOverUnderAmt());
				
				/*
				 *  Masud @ sysnova.com
				 *  Updated: 20-02-2012
				 *  Corrected issue: Payment amount is deducted from the Allocated amount. 
				 *  This becomes available amount for allocations of a Payment Document.  
				 */ 
				
				if (allocatedAmt != null) 
				{
					allocatedAmt = allocatedAmt.abs();	//	is absolute
					openAmt = openAmt.subtract(allocatedAmt);
				} 
				
				if (!invoice.isReceipt())
					openAmt = openAmt.negate();
				log.fine("Available=" + openAmt);
				System.out.println("Available=" + openAmt);
				
				/**
				 * Rifat BLOCKED for requested by shohorab vai
				 * Date 11 jan 2021
				 * Mail: Auto allocation
				if (dateAcct == null || invoice.getDateAcct().after(dateAcct))
					dateAcct = invoice.getDateAcct();
					*///rifat end
				totalInvoices = totalInvoices.add(openAmt); 
			}
		
		}
		}
		//System.out.println("totalInvoices::"+totalInvoices);
		//	must be either AP or AR balance
		if (totalInvoices.signum() != totalPayments.signum())
		{
			log.fine("Signum - Invoices=" + totalInvoices.signum() 
				+ " <> Payments=" + totalPayments.signum());
			System.out.println("Signum - Invoices=" + totalInvoices.signum() 
					+ " <> Payments=" + totalPayments.signum());
			return 0;
		}

		BigDecimal difference = totalInvoices.subtract(totalPayments);
		BigDecimal maxAmt = totalInvoices.abs().min(totalPayments.abs());
		if (totalInvoices.signum() < 0)
			maxAmt = maxAmt.negate();
		log.info("= Invoices=" + totalInvoices 
			+ " - Payments=" + totalPayments 
			+ " = Difference=" + difference + " - Max=" + maxAmt);

	/*
	 * Payment Part Allocation
	*/
		//	Allocate Payments up to max
		BigDecimal allocatedPayments = Env.ZERO;
		for (int p = 0; p < m_payments.length; p++)
		{
			Object l=new ArrayList<Object>();
			l=m_payments[p];
			Exception e=null;
		try{
		if((MPayment)l instanceof MPayment)
			{
			MPayment payment = (MPayment) m_payments[p];
			if (payment.isAllocated())
				continue;
			if (payment.getC_Currency_ID() != C_Currency_ID)
				continue;
			BigDecimal allocatedAmt = payment.getAllocatedAmt();
//			if (allocatedAmt != null && allocatedAmt.signum() != 0)  //masud 
//				continue;    
			BigDecimal availableAmt = payment.getPayAmt()
				.add(payment.getDiscountAmt())
				.add(payment.getWriteOffAmt())
				.add(payment.getOverUnderAmt());
			//rifat added this
			if (allocatedAmt != null) 
			{
				allocatedAmt = allocatedAmt.abs();	//	is absolute
				availableAmt = availableAmt.subtract(allocatedAmt);
			} 
			if (!payment.isReceipt()) 
				availableAmt = availableAmt.negate();
			allocatedPayments = allocatedPayments.abs().add(availableAmt);
			if ((totalInvoices.signum() > 0 && allocatedPayments.compareTo(maxAmt) > 0)
				|| (totalInvoices.signum() < 0 && allocatedPayments.compareTo(maxAmt) < 0))
			{
				BigDecimal diff = allocatedPayments.subtract(maxAmt);
				availableAmt = availableAmt.subtract(diff);
				allocatedPayments = allocatedPayments.subtract(diff);
			}
			log.fine("Payment Allocated=" + availableAmt);
			//System.out.println("Payment Allocated=" + availableAmt);
			 /* Rifat BLOCKED for requested by shohorab vai
			 * Date 11 jan 2021
			 * Mail: Auto allocation
			if (!createAllocation(C_Currency_ID, "BP Oldest (" + difference.abs() + ")", 
				dateAcct, availableAmt, null, null, null, 
				payment.getC_BPartner_ID(), payment.getC_Payment_ID(), 0, payment.getAD_Org_ID()))
				*/
			//rifat added
			if (!createAllocation(C_Currency_ID, "BP Oldest (" + difference.abs() + ")", 
					date2, availableAmt, null, null, null, 
					payment.getC_BPartner_ID(), payment.getC_Payment_ID(), 0, payment.getAD_Org_ID()))
			{
				throw new AdempiereSystemError("Cannot create Allocation");
			}
			if (allocatedPayments.compareTo(maxAmt) == 0)
				break;
			}
		}	
		catch (Exception e1) {
			// TODO: handle exception
			e=e1;
		}
			 //((MInvoice)l instanceof MInvoice)
		finally	{
			if(e!=null){
				MInvoice payment = (MInvoice) m_payments[p];
			if (payment.isPaid())
				continue;
			if (payment.getC_Currency_ID() != C_Currency_ID)
				continue;
			BigDecimal availableAmt = payment.getOpenAmt(true, null);
			//	Foreign currency
			if (!payment.isSOTrx())
				availableAmt = availableAmt.negate();
			allocatedPayments = allocatedPayments.add((availableAmt).abs()); //by abs() make AR Credit Memo +ve 
			if ((totalInvoices.signum() > 0 && allocatedPayments.compareTo(maxAmt) > 0)
				|| (totalInvoices.signum() < 0 && allocatedPayments.compareTo(maxAmt) < 0))
			{
				BigDecimal diff = allocatedPayments.subtract(maxAmt);
				availableAmt = availableAmt.abs().subtract(diff);     //30-12-12 abs by shyamal
				availableAmt=availableAmt.negate();						//30-12-12 line added by shyamal
				allocatedPayments = allocatedPayments.subtract(diff);
			}
			log.fine("Payment Allocated=" + availableAmt);
			//System.out.println("Payment Allocated=" + availableAmt);
			/**
			 * Rifat BLOCKED for requested by shohorab vai
			 * Date 11 jan 2021
			 * Mail: Auto allocation
			if (!createAllocation(C_Currency_ID, "BP Oldest (" + difference.abs() + ")", 
				dateAcct, availableAmt, null, null, null, 
				payment.getC_BPartner_ID(), 0, payment.getC_Invoice_ID(),payment.getAD_Org_ID()))
				*/
			//
			if (!createAllocation(C_Currency_ID, "BP Oldest (" + difference.abs() + ")", 
					date2, availableAmt, null, null, null, 
					payment.getC_BPartner_ID(), 0, payment.getC_Invoice_ID(),payment.getAD_Org_ID()))
			{
				throw new AdempiereSystemError("Cannot create Allocation");
				
			}
			if (allocatedPayments.compareTo(maxAmt) == 0)
				break;
				
			}
		}
		}	//	for all payments
		
   /*
	* Invoice Alloaction Part	
    */
		//	Allocated Invoices up to max
		BigDecimal allocatedInvoices = Env.ZERO;
		for (int i = 0; i < m_invoices.length; i++)
		{
			Object l=new ArrayList<Object>();
			l=m_invoices[i];
			Exception e=null;
		try{
			if((MInvoice)l instanceof MInvoice)
			{
			MInvoice invoice =(MInvoice) m_invoices[i];
			if (invoice.isPaid())
				continue;
			if (invoice.getC_Currency_ID() != C_Currency_ID)
				continue;
			BigDecimal openAmt = invoice.getOpenAmt(true, null);
			if (!invoice.isSOTrx())
				openAmt = openAmt.negate();
			allocatedInvoices = allocatedInvoices.add(openAmt);
			if ((totalInvoices.signum() > 0 && allocatedInvoices.compareTo(maxAmt) > 0)
				|| (totalInvoices.signum() < 0 && allocatedInvoices.compareTo(maxAmt) < 0))
			{
				BigDecimal diff = allocatedInvoices.subtract(maxAmt);
				openAmt = openAmt.subtract(diff);
				allocatedInvoices = allocatedInvoices.subtract(diff);
			}
			if (openAmt.signum() == 0)
				break;
			
			log.fine("Invoice Allocated=" + openAmt);
			//System.out.println("Invoice Allocated=" + openAmt);
			/**
			 * Rifat BLOCKED for requested by shohorab vai
			 * Date 11 jan 2021
			 * Mail: Auto allocation
			if (!createAllocation(C_Currency_ID, "BP Oldest (" + difference.abs() + ")", 
				dateAcct, openAmt, null, null, null, 
				invoice.getC_BPartner_ID(), 0, invoice.getC_Invoice_ID(), invoice.getAD_Org_ID()))
				*/
			//
			if (!createAllocation(C_Currency_ID, "BP Oldest (" + difference.abs() + ")", 
					date2, openAmt, null, null, null, 
					invoice.getC_BPartner_ID(), 0, invoice.getC_Invoice_ID(), invoice.getAD_Org_ID()))
			{
				throw new AdempiereSystemError("Cannot create Allocation");
			}
			if (allocatedInvoices.compareTo(maxAmt) == 0)
				break;
			}	//	for all invoices
		}
		catch (Exception e1) {
			// TODO: handle exception
			e=e1;
		}
			 //-ve Payment treated as invoice
		finally	{
			if(e!=null){

				MPayment invoice = (MPayment) m_invoices[i];
				if (invoice.isAllocated())
					continue;
				if (invoice.getC_Currency_ID() != C_Currency_ID)
					continue;
				BigDecimal allocatedAmt = invoice.getAllocatedAmt();
				if(allocatedAmt!=null)
					allocatedAmt=allocatedAmt.abs();
				//**** Blocked by RifatHim
//				if (allocatedAmt != null && allocatedAmt.signum() != 0)  //masud 
//					continue;    
				BigDecimal openAmt = invoice.getPayAmt()
					.add(invoice.getDiscountAmt())
					.add(invoice.getWriteOffAmt())
					.add(invoice.getOverUnderAmt());
				//**** added by RifatHim
				if (allocatedAmt != null) 
				{
					allocatedAmt = allocatedAmt.abs();	//	is absolute
					openAmt = openAmt.abs().subtract(allocatedAmt);  //abs by shyamal
					openAmt = openAmt.negate();					//negete added by shyamal
				} 
				if (!invoice.isReceipt()) 
					openAmt = openAmt.negate();
				allocatedInvoices = allocatedInvoices.abs().add((openAmt).abs());
				if ((totalInvoices.signum() > 0 && allocatedInvoices.compareTo(maxAmt) > 0)
					|| (totalInvoices.signum() < 0 && allocatedInvoices.compareTo(maxAmt) < 0))
				{
					BigDecimal diff = allocatedInvoices.subtract(maxAmt); ;
					openAmt = openAmt.abs().subtract(diff);    //abs added by shyamal
					openAmt = openAmt.negate();					//negete added by shyamal
					allocatedInvoices = allocatedInvoices.subtract(diff);
				}
				log.fine("Payment Allocated=" + openAmt);
				//System.out.println("Payment Allocated=" + availableAmt);
				/**
				 * Rifat BLOCKED for requested by shohorab vai
				 * Date 11 jan 2021
				 * Mail: Auto allocation
				if (!createAllocation(C_Currency_ID, "BP Oldest (" + difference.abs() + ")", 
					dateAcct, openAmt, null, null, null, 
					invoice.getC_BPartner_ID(), invoice.getC_Payment_ID(), 0, invoice.getAD_Org_ID()))
					*/
				//rifat added
				if (!createAllocation(C_Currency_ID, "BP Oldest (" + difference.abs() + ")", 
						date2, openAmt, null, null, null, 
						invoice.getC_BPartner_ID(), invoice.getC_Payment_ID(), 0, invoice.getAD_Org_ID()))
				{
					throw new AdempiereSystemError("Cannot create Allocation");
				}
				if (allocatedInvoices.compareTo(maxAmt) == 0)
					break;
			 }
			}		
		}
		
		if (allocatedPayments.compareTo(allocatedInvoices) != 0)
		{
			throw new AdempiereSystemError("Allocated Payments=" + allocatedPayments
				+  " <> Invoices=" + allocatedInvoices);
		}
		//processAllocation();	//===blocked by shusmita on 2023-10-29
		//===Added by Shusmita on 2023-10-29
		if(!processAllocation()) {
			isCommit=false; 
		}
		//===End
		return 1;
	}	//	allocateOldestFirst
	
	
	
	/**********************************************************************************************
	 * 	Create Allocation allocation
	 *	@param C_Currency_ID currency
	 *	@param description decription
	 *	@param Amount amount
	 *	@param DiscountAmt discount
	 *	@param WriteOffAmt write off
	 *	@param OverUnderAmt over under
	 *	@param C_BPartner_ID partner
	 *	@param C_Payment_ID payment
	 *	@param C_Invoice_ID invoice
	 *	@return true if created
	 */
	private boolean createAllocation (int C_Currency_ID, String description, 
		Timestamp dateAcct, BigDecimal Amount, 
		BigDecimal DiscountAmt, BigDecimal WriteOffAmt, BigDecimal OverUnderAmt,
		int C_BPartner_ID, int C_Payment_ID, int C_Invoice_ID, int AD_Org_ID)
	{
		//	Process old Allocation 
		if (m_allocation != null && m_allocation.getC_Currency_ID() != C_Currency_ID)
			//processAllocation(); //===Blocked by Shusmita on 2023-10-29
		//===Added by Shusmita on 2023-10-29
		{			
			if(!processAllocation()) {
				isCommit=false; 
			}			
		}
		//===End
		
		//	New Allocation
		if (m_allocation == null)
		{
			//m_allocation = new MAllocationHdr (getCtx(), false, dateAcct,	//	automatic 
			m_allocation = new MAllocationHdr (getCtx(), false, date2,	//	automatic 		
				C_Currency_ID, "Auto " + description, get_TrxName());
			m_allocation.setAD_Org_ID(AD_Org_ID);
			if (!m_allocation.save())
				return false;
		}
		
		//	New Allocation Line
		MAllocationLine aLine = new MAllocationLine (m_allocation, Amount, 
			DiscountAmt, WriteOffAmt, OverUnderAmt);
		aLine.setC_BPartner_ID(C_BPartner_ID);
		aLine.setC_Payment_ID(C_Payment_ID);
		aLine.setC_Invoice_ID(C_Invoice_ID);
		return aLine.save();
	}	//	createAllocation

	/**
	 * 	Process Allocation
	 *	@return true if processes/saved or none
	 */
	private boolean processAllocation()
	{
		if (m_allocation == null)
			return true;
		boolean success = m_allocation.processIt(MAllocationHdr.DOCACTION_Complete);
		if (success)
			success = m_allocation.save();
		else
			m_allocation.save();
		addLog(0, m_allocation.getDateAcct(), null, m_allocation.getDescription());
		m_allocation_list.add(""+m_allocation.getC_AllocationHdr_ID()); //29 June 10
		m_allocation = null;
		return success;
	}	//	processAllocation
	
	private String getOrgAccess(String TableName)
	{
		/** 
		 * Asad @ Sysnova
		 * 29 December,2009
		 * Impose the Organization based filter. 
		 * The Conditions are fetched using adempiere built in method
		 */
		
		int AD_User_ID = Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");						
		String orgAccess = "";
		MRole role = new MRole(Env.getCtx(),Env.getAD_Role_ID(Env.getCtx()),null);
		boolean isUseUserOrgAccess=role.isUseUserOrgAccess();
		if(!isUseUserOrgAccess)
		{
			orgAccess = "SELECT DocumentNo FROM "+TableName;
			orgAccess = role.addAccessSQL (orgAccess, TableName, true, false);
			//take only Access restriction condition		
			orgAccess = orgAccess.substring(orgAccess.indexOf("WHERE", 0)+"WHERE".length(), orgAccess.length());
		/*	orgAccess=orgAccess+ " AND " +
					" CreatedBy IN" +
					"(SELECT usrs.AD_User_ID " +
					"FROM AD_User usr " +
					"JOIN AD_User usrs ON (usr.AD_User_ID = "+AD_User_ID+" AND usr.AD_Org_ID = usrs.AD_Org_ID) " +
					") ";*/
		}
		else
		{
			orgAccess = "";
			String ad_org_str="";
			StringBuffer sql = new StringBuffer("" +
					" SELECT AD_Org_ID " +
					" FROM  " +
					" AD_User_OrgAccess " +
					" WHERE " +
					" AD_User_ID="+AD_User_ID+
					" AND ISACTIVE='Y'" +
					" AND ISREADONLY='N'" +
					"");
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					while (rs.next())
					{
						String ad_org_id=rs.getString(1);
						ad_org_str=ad_org_str+ad_org_id+",";
					}
					if(ad_org_str.endsWith(","))
					{
						ad_org_str=ad_org_str.substring(0, ad_org_str.length()-1);
					}
					rs.close();
					pstmt.close();
				}
				catch (SQLException e)
				{
					log.log(Level.SEVERE, sql.toString(), e);
				}
				if(!ad_org_str.equals(""))
				{
			/*		orgAccess=" AD_Org_ID in ("+ad_org_str+") AND " +
					" CreatedBy IN " +
					"(SELECT usrs.AD_User_ID " +
					"FROM AD_User usr " +
					"JOIN AD_User usrs ON (usr.AD_User_ID = "+AD_User_ID+" AND usr.AD_Org_ID = usrs.AD_Org_ID) " +
					") ";
			*/		
				}
			
		}
		
		/** 
		 * At this stage "orgAccess" string contains the Access filter only,
		 * more filter can be added with this string (Like Created By)
		 */
		
		if(p_C_Activity_ID > 0)
		{
			orgAccess = orgAccess+" AND "+TableName+".C_Activity_ID = "+p_C_Activity_ID+" ";
		}
		
		orgAccess = " AND "+orgAccess;
		//System.out.println("orgAccess================"  +orgAccess);
		return orgAccess;
	}
	
	/**
	 * 	Match Payment
	 *  @date 26 June 10
	 *	@return 
	 */
	private int matchPayment(int m_allocation_id) throws Exception
	{
		//int m_allocation_id=1041127;
		//int m_allocation_id=0;
		//		if (m_allocation != null) 
		//		{
		//			m_allocation_id=m_allocation.getC_AllocationHdr_ID();
		//		}
		//m_allocation_id=1011722;
		//System.out.println("m_allocation_id::"+m_allocation_id);
		if(m_allocation_id<0)
			return 1;
		MAllocationHdr m_allocation=new MAllocationHdr(getCtx(), m_allocation_id, get_TrxName());
		//System.out.println("matchPayment()================1");
		//HashMap invMap=new HashMap();
		SortedMap invMap = new TreeMap();
		ArrayList pmtlist = new ArrayList();
		
		/**	Payments				*/
		MPayment[] 		mPayments = null;
		/** Invoices				*/
		MInvoice[] 		mInvoices = null;

		ArrayList<MPayment> paymentlist = new ArrayList<MPayment>();
		ArrayList<MInvoice> invoicelist = new ArrayList<MInvoice>();
		BigDecimal totalInvoices = Env.ZERO;
		BigDecimal totalPayments = Env.ZERO;
		BigDecimal amt = Env.ZERO;
		//System.out.println("matchPayment()================2");
		MAllocationLine[] m_lines=m_allocation.getLines(true);
		for (int i = 0; i < m_lines.length; i++)
		{
			MAllocationLine mAllocationLine = m_lines[i];
			int C_Payment_ID=mAllocationLine.getC_Payment_ID();
			int C_invoice_ID=mAllocationLine.getC_Invoice_ID();
			amt=mAllocationLine.getAmount();
			if(C_Payment_ID !=0)
			{
				MPayment payment = new MPayment (getCtx(), C_Payment_ID, get_TrxName());
				paymentlist.add (payment);
				totalPayments = totalPayments.add(amt); 
			}
			if(C_invoice_ID !=0)
			{
				MInvoice invoice = new MInvoice (getCtx(), C_invoice_ID, get_TrxName());
				invoicelist.add (invoice);
				totalInvoices = totalInvoices.add(amt);
			}
		}
		
		mPayments = new MPayment[paymentlist.size ()];
		paymentlist.toArray (mPayments);

		mInvoices = new MInvoice[invoicelist.size ()];
		invoicelist.toArray (mInvoices);

		int count = 0;
		
		BigDecimal payment_restOfAmt=Env.ZERO;
		BigDecimal invoice_restOfAmt=Env.ZERO;

//		System.out.println("matchPayment()================mPayments:"+mPayments);
//		System.out.println("matchPayment()================mInvoices:"+mInvoices);
		
		
		for (int p = 0; p < mPayments.length; p++)
		{
			MPayment payment = mPayments[p];
			if(payment !=null)
			{
				//System.out.println("matchPayment()================payment:"+payment.get_ID());
				if(!payment.getDocStatus().equals(MPayment.DOCSTATUS_Completed))
					continue;
				BigDecimal pmt_allocatedAmt=Env.ZERO;
				if(payment_restOfAmt.compareTo(Env.ZERO)==0)
				{
					pmt_allocatedAmt = payment.getAllocatedAmt();
				}
				else
				{
					pmt_allocatedAmt=payment_restOfAmt;
				}
				 
				for (int i = 0; i < mInvoices.length; i++)
				{
					MInvoice invoice = mInvoices[i];
					if(invoice !=null)
					{
						if(!invoice.getDocStatus().equals(MInvoice.DOCSTATUS_Completed))
							continue;

						//System.out.println("matchPayment()================invoice:"+invoice.get_ID());
						int C_Invoice_ID=invoice.getC_Invoice_ID();
						if(invMap.containsKey(""+C_Invoice_ID))
						{
							pmtlist=(ArrayList)invMap.get(""+C_Invoice_ID);
						}
						else
						{
							pmtlist=new ArrayList();
						}
						
						
						BigDecimal inv_allocatedAmt=Env.ZERO;
						if(invoice_restOfAmt.compareTo(Env.ZERO)==0)
						{
							inv_allocatedAmt=invoice.getAllocatedAmt();
							
						}
						else
						{
							inv_allocatedAmt=invoice_restOfAmt;
						}
						BigDecimal difference = pmt_allocatedAmt.subtract(inv_allocatedAmt);
						if(difference.signum()>0) //55-52=3
						{
							mInvoices[i] = null;		//	remove invoice
							payment_restOfAmt=difference;
							pmt_allocatedAmt=payment_restOfAmt;
							invoice_restOfAmt=Env.ZERO;

							Vector v=new Vector();
							v.add(""+payment.getC_Payment_ID());
							v.add(payment.getDateTrx());
							v.add(inv_allocatedAmt);
							pmtlist.add(v);
						}
						if(difference.signum()==0)//52-52=0
						{
							Vector v=new Vector();
							v.add(""+payment.getC_Payment_ID());
							v.add(payment.getDateTrx());
							v.add(pmt_allocatedAmt);
							pmtlist.add(v);
							
							invMap.put(""+C_Invoice_ID, pmtlist);

							mInvoices[i] = null;		//	remove invoice
							mPayments[p] = null;        //	remove payment
							payment = null;
							payment_restOfAmt=Env.ZERO;
							invoice_restOfAmt=Env.ZERO;
							break;
						}
						if(difference.signum()<0)//3-52=-42
						{
							Vector v=new Vector();
							v.add(""+payment.getC_Payment_ID());
							v.add(payment.getDateTrx());
							v.add(pmt_allocatedAmt);
							pmtlist.add(v);

							mPayments[p] = null;        //	remove payment
							payment = null;
							invoice_restOfAmt=difference.abs();
							payment_restOfAmt=Env.ZERO;
							invMap.put(""+C_Invoice_ID, pmtlist);
							break;
						}
						invMap.put(""+C_Invoice_ID, pmtlist);
					}//if invoice is not null
					else
					{
						//System.out.println("inv null");
					}
				}	//	for all invoices
			}//if payment is not null 
			else
			{
				//System.out.println("payment null");
			}
		}	//	for all payments
		
		Timestamp trxDate=null;
		Iterator iterator = invMap.keySet().iterator();
	    while (iterator.hasNext()) 
	    {
	      Object key = iterator.next();
	      int C_Invoice_ID=Integer.parseInt(((String)key));
	      //System.out.println("key : " + key + " value :" + invMap.get(key));
	      ArrayList val=null;
	      BigDecimal pmt_amt=Env.ZERO;
	      if(invMap.get(key) !=null)
	      {
	    	  val=(ArrayList)invMap.get(key);
	    	  for (int a = 0; a < val.size(); a++)
			  {
	    		Vector v =null;  
	    		if(val.get(a) !=null) 
	    		{	
	    			v = (Vector)val.get(a);
	    			String pmt_id_str=(String)v.get(0);
	    			int pmt_id=Integer.parseInt(pmt_id_str);
	    			trxDate=(Timestamp)v.get(1);
	    			pmt_amt=(BigDecimal)v.get(2);
	    			//System.out.println(" value :" + pmt_id+"==="+trxDate+"===="+pmt_amt);
	    			int C_Payment_ID=pmt_id;
	    			X_C_MatchPayment x_C_MatchPayment=new X_C_MatchPayment(getCtx(),0,get_TrxName());
	    			x_C_MatchPayment.setC_Invoice_ID(C_Invoice_ID);
	    			x_C_MatchPayment.setC_Payment_ID(C_Payment_ID);
	    			x_C_MatchPayment.setDateTrx(trxDate);
	    			x_C_MatchPayment.setAmount(pmt_amt);
	    			x_C_MatchPayment.setC_AllocationHdr_ID(m_allocation_id);
	    			x_C_MatchPayment.save();
	    		}
			  }
	      }
	      
	    }
		
		System.out.println("invMap::"+invMap);
		count=1;
		return count;
	}
	
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	private String			m_trxName = null;
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx

}	//	AllocationAuto