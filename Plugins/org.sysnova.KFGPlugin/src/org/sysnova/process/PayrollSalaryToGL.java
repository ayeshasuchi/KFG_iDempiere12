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
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level;

import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MJournal;
import org.compiere.model.MJournalBatch;
import org.compiere.model.MJournalLine;
import org.compiere.model.MPayment;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.sysnova.model.MHRProcess;
import org.sysnova.model.MInvoiceLineExt;
import org.eevolution.model.X_HR_Period;

/**
 *	Payroll processed salary for GL entry Process
 *	
 *  @author shyamal on: 23-08-2020
 */
public class PayrollSalaryToGL extends SvrProcess
{
	private int			p_HR_Period_ID = 0;
	private int			p_AD_Org_ID = 0;

	int line=0;
	Timestamp periodStartDate=null;
	Timestamp periodEndDate=null;
	String periodName="";
	int c_period_id=0;
	int orgcounter=0;
	int ad_ParentOrg_id=0;
	
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("HR_Period_ID"))
				p_HR_Period_ID = para[i].getParameterAsInt();
			else if (name.equals("AD_Org_ID"))
				p_AD_Org_ID = para[i].getParameterAsInt();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
		X_HR_Period period=new X_HR_Period(getCtx(), p_HR_Period_ID, get_TrxName());
		periodStartDate=period.getStartDate();
		periodEndDate=period.getEndDate();
		periodName=period.getName();
		int clientID=Env.getAD_Client_ID(getCtx());

		String sql ="select c_period_id from c_period where ad_client_id="+clientID+" and startdate='"+periodStartDate+"' and enddate='"+periodEndDate+"'";
		c_period_id=DB.getSQLValue(get_TrxName(), sql);
	}	//	prepare

	/**
	 * 	Process
	 *	@return message
	 *	@throws Exception
	 */
	
	protected String doIt() throws Exception
	{
		invoiceCreation();
		journalCreation();
		return "OK";	
	}

	protected void invoiceCreation() throws Exception
	{
		DateFormat dateFormat1 = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date dateStart = new Date();
		
		String ext="";
		if(p_AD_Org_ID>0)
			ext="ad_org_id="+p_AD_Org_ID+" and";
		String sql ="select distinct ad_org_id from T_HR_PayrollPostingData where "+ext+" hr_period_id="+p_HR_Period_ID+" and processed='N'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				line=0;
				int ad_org_id=rs.getInt("ad_org_id");
				int inv_ID=isInvoiceExist(ad_org_id);
				if(inv_ID==1) continue;
				int invoiceid=getDetailForInvoiceVendor(p_HR_Period_ID, ad_org_id);
				orgcounter++;
				MInvoice invprocess = new MInvoice(getCtx(), invoiceid, get_TrxName());
		        boolean ok = invprocess.processIt(MInvoice.ACTION_Complete); 
		        boolean invsaved =invprocess.save();
		        if(invsaved)
		        {
		        	getPaymentData(ad_org_id,invoiceid);
		        }
		        processedPostingData(ad_org_id);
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
	protected void journalCreation() throws Exception
	{
		DateFormat dateFormat1 = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date dateStart = new Date();
		
		String ext="";
		if(p_AD_Org_ID>0)
			ext="ad_org_id="+p_AD_Org_ID+" and";
		String sql ="select distinct ad_org_id from T_HR_PayrollPostingData where "+ext+" hr_period_id="+p_HR_Period_ID+" and processed='N'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				line=0;
				int ad_org_id=rs.getInt("ad_org_id");
				int batch_ID=isJournalExist(ad_org_id);
				if(batch_ID>0) continue;
				parentOrg_id(ad_org_id);
				getDetails(p_HR_Period_ID, ad_org_id);
			
				orgcounter++;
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
	
	private int getDetailForInvoiceVendor(int hr_period_id, int ad_org_id)
	{
		int invoiceid=createInvoice(ad_org_id);
		
		String sql = "select ad_org_id,hr_period_id,hr_employee_function_id,hr_employee_functionline_id,c_charge_id,amount \n" + 
				" from T_HR_PayrollPostingData where  hr_period_id="+hr_period_id+" and ad_org_id="+ad_org_id+"";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int org_id=rs.getInt("ad_org_id");
				int hr_function_id=rs.getInt("hr_employee_function_id");
				int hr_functionLine_id=rs.getInt("hr_employee_functionline_id");
				int c_charge_id=rs.getInt("c_charge_id");
				BigDecimal amount=rs.getBigDecimal("amount");
				line=line+10;
				System.out.println("Data inerting."+line);
				//int batchid=createJournalBatch(ad_org_id);
				
				if(invoiceid>0)
					createInvoiceLine(invoiceid, org_id, hr_function_id, hr_functionLine_id,c_charge_id,amount);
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
	return invoiceid;	
	}
	private int createInvoice(int ad_org_id)
	{
		MInvoice inv=new MInvoice(getCtx(), 0, get_TrxName());
		inv.setAD_Org_ID(ad_org_id);
		inv.setIsSOTrx(false);
		inv.setC_BPartner_ID(1001277); //salarypayable
		inv.setDateAcct(periodEndDate);
		inv.setDateInvoiced(periodEndDate);
		inv.setDescription("Payroll salary for the period: "+periodName);
		inv.setDocStatus("DR");
		inv.setDocAction("CO");
		inv.setC_Currency_ID(322); //BDT
		inv.setC_DocType_ID(1000005); //AP Invoice
		inv.save();
		int inv_id=inv.get_ID();
		return inv_id;
	}
	
	private void createInvoiceLine(int invoiceid, int ad_org_id, int hr_function_id, int hr_functionLine_id, int c_charge_id, BigDecimal amount)
	{
		MInvoiceLineExt invl=new MInvoiceLineExt(getCtx(), 0, get_TrxName());
		invl.setC_Invoice_ID(invoiceid);
		invl.setAD_Org_ID(ad_org_id);
		invl.setC_Charge_ID(c_charge_id);
		invl.setQtyInvoiced(new BigDecimal(1));
		invl.setQtyEntered(new BigDecimal(1));
		invl.setPriceEntered(amount);
		invl.setPriceActual(amount);
		invl.setPriceList(amount);
		invl.setLineNetAmt(amount);
		invl.setHR_Employee_Function_ID(hr_function_id);
		invl.setUser1_ID(hr_functionLine_id);
		invl.setDescription("Payroll salary for the period: "+periodName);
		invl.save();
	}
	
	private void getDetails(int hr_period_id, int ad_org_id)
	{
		int journalid=0;
		int batchid=createJournalBatch(ad_org_id);
		if(batchid>0)
		{
			journalid=createJournal(batchid, ad_org_id);
		}
		
		String sql = "select ad_org_id,hr_employee_function_id,hr_employee_functionline_id,conceptacct_id,conceptacct2_id,accountsign,amount::numeric(30,10) as amount,datatype,\n"+
				" row_number() OVER (partition by  conceptacct2_id,accountsign) as sl,\n" + 
				"sum(amount::numeric(30,10)) over (partition by conceptacct2_id,accountsign) as total \n" + 
				"from    \n" +
				"( \n"+
				"\n" + 
				"Select ad_org_id,hr_employee_function_id,hr_employee_functionline_id,conceptacct as conceptacct_id,conceptacct2 as conceptacct2_id,'D' as accountsign,sum(amt) as amount,'P' as datatype\n" + 
				"from\n" + 
				"(\n" + 
				"Select count(e_group) e_group,employee_group,t.hr_Employee_id,org,ad_org_id,sum(get_basic) as basic_amount,\n" + 
				" hr_employee_function_id,empfunction,hr_employee_functionline_id,functiondept,concept,conceptvalue,conceptacct,conceptacct2,\n" + 
				" case when conceptvalue='7771' then sum(((get_basic*2)/365)*diff_month)\n" + 
				" when conceptvalue='7772' then sum(((case when employee_group='Management' then (get_basic/2) else get_basic end)/365)*diff_month) \n" + 
				" when conceptvalue='7773' then coalesce(sum(case when (diff_year >=5 and diff_year<10 and employee_group='Management') then ((get_basic/365)*		   diff_month) when diff_year >=10 and employee_group='Management' then (((get_basic*1.5)/365)*diff_month)\n" + 
				" when (diff_year >=1 and diff_year<10 and employee_group='Non Management') then ((get_basic/365)*diff_month)\n" + 
				" when (diff_year >=10 and employee_group='Non Management') then (((get_basic*1.5)/365)*diff_month) end),0) end as amt\n" + 
				"\n" + 
				"From\n" + 
				"  (\n" + 
				"  SELECT count(e_group) e_group,employee_group,P.hr_employee_id,diff_month,diff_year,get_basic,org,\n" + 
				"   hr_employee_function_id,empfunction,hr_employee_functionline_id,functiondept,concept,conceptvalue,conceptacct,conceptacct2,\n" + 
				" ad_org_id\n" + 
				//"limit 1) as ad_org_id\n" + 
				" FROM\n" + 
				" (\n" + 
				" SELECT (e_group) e_group, employee_group,P.hr_employee_id,P.ad_org_id,diff_days as diff_month,diff_year,\n" + 
				"  (case when presentsalary is not null  then presentsalary else current_basic_amount end ) as get_basic,\n" + 
				"  (select distinct name from ad_org where (ad_org_id=P.ad_org_id) and isactive='Y' AND ad_org_id !=0) as org,\n" + 
				"  hr_employee_function_id,empfunction,hr_employee_functionline_id,functiondept,concept,conceptvalue,conceptacct,conceptacct2 \n" + 
				"\n" + 
				" FROM\n" + 
				" (\n" + 
				" SELECT  count(e.hr_employee_group) as e_group,e.hr_employee_id,e.c_bpartner_id,e.ad_org_id,e.name,e.startdate,\n" + 
				"  (case when e.hr_employee_group ='MT' Then 'Management' else 'Non Management' end) as employee_group,\n" + 
				"  case when (select enddate from hr_period where HR_Period_ID = "+p_HR_Period_ID+" and periodno<=12)::date>=e.startdate then\n" + 
				"  (select ((select enddate from hr_period where HR_Period_ID = "+p_HR_Period_ID+" and periodno<=12)::date - (case when (select startdate from hr_period where HR_Period_ID = "+p_HR_Period_ID+" and periodno<=12)::date>=e.startdate then (select startdate from hr_period where HR_Period_ID = "+p_HR_Period_ID+" and periodno<=12)::date else e.startdate end)::date+1)) end as diff_days,\n" + 
				"  \n" + 
				"   date_part('year',age((select enddate from hr_period where HR_Period_ID = "+p_HR_Period_ID+" and periodno<=12),e.startdate-Interval '1 day')) as diff_year,\n" + 
				"\n" + 
				"  (select sum(ab.amount) from hr_attribute ab where ab.hr_concept_id=(select hr_concept_id from hr_concept where type='B' and isactive='Y')\n" + 
				"   and ab.c_bpartner_id=e.c_bpartner_id) as current_basic_amount,\n" + 
				"              \n" + 
				"  fn.hr_employee_function_id,fn.function as empfunction,ef.hr_employee_functionline_id, \n" + 
				"  ef.value||'-'||ef.department as functiondept,c.name as concept,c.value as conceptvalue,\n" + 
				"  case when e.hr_employee_group='MT' then ca.user1_id when e.hr_employee_group='NM' then ca.user2_id end as conceptacct,\n" + 
				"case when e.hr_employee_group='MT' then ca.userelement1_id when e.hr_employee_group='NM' then ca.userelement2_id end as conceptacct2 \n"+
				"\n" + 
				" FROM hr_employee e\n" + 
				"  left join hr_employee_functionline ef on(e.hr_employee_functionline_id=ef.hr_employee_functionline_id)\n" + 
				"  join hr_employee_function fn on(ef.hr_employee_function_id=fn.hr_employee_function_id)\n" + 
				"  join hr_attribute att on(e.hr_employee_id=att.hr_employee_id)\n" + 
				"  join hr_concept c on(att.hr_concept_id=c.hr_concept_id)\n" + 
				"  left join HR_Concept_Acct ca on(c.HR_Concept_ID=ca.HR_Concept_ID)  \n" + 
				"\n" + 
				" WHERE (e.ad_org_id="+ad_org_id+") and isprovision='Y' AND e.ad_org_id !=0 and e.isactive='Y'\n" + 
				//"   and (e.hr_employee_group=null or null is null)\n" + 
				"\n" + 
				" GROUP BY employee_group,e.hr_employee_id,e.c_bpartner_id,e.ad_org_id,\n" + 
				"     fn.hr_employee_function_id,fn.function,ef.hr_employee_functionline_id,c.name,ca.user1_id,ca.user2_id,c.value,ca.userelement1_id,ca.userelement2_id \n" + 
				" ORDER BY employee_group\n" + 
				"     ) P\n" + 
				"Left join\n" + 
				"(\n" + 
				" SELECT hr_employee_id,max(coalesce((presentsalary+incrementamount),0)) as presentsalary,max(servicedate) servicedate\n" + 
				" FROM hr_history h\n" + 
				" WHERE h.type='N' and processed='Y' and isactive='Y'\n" + 
				"	and (h.ad_org_id="+ad_org_id+")\n" + 
				"	AND (h.servicedate between (select startdate from hr_period where HR_Period_ID = "+p_HR_Period_ID+" and periodno<=12) and (select enddate from hr_period where HR_Period_ID = "+p_HR_Period_ID+" and periodno<=12))\n" + 
				"       GROUP BY hr_employee_id\n" + 
				" ) M on (M.hr_employee_id = P.hr_employee_id)\n" + 
				" ) as p\n" + 
				" GROUP BY org,employee_group,P.ad_org_id,diff_month,P.hr_employee_id,diff_year,get_basic,\n" + 
				" hr_employee_function_id,empfunction,hr_employee_functionline_id,functiondept,concept,conceptvalue,conceptacct,conceptacct2 \n" + 
				" ) as t\n" + 
				" GROUP BY org,employee_group,t.hr_Employee_id,ad_org_id,\n" + 
				" hr_employee_function_id,empfunction,hr_employee_functionline_id,functiondept,concept,conceptvalue,conceptacct,conceptacct2 \n" + 
				") as p group by ad_org_id,hr_employee_function_id,hr_employee_functionline_id,conceptacct,conceptacct2 \n" + 
				") as p order by datatype";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int org_id=rs.getInt("ad_org_id");
				int hr_function_id=rs.getInt("hr_employee_function_id");
				int hr_functionLine_id=rs.getInt("hr_employee_functionline_id");
				int c_elementvalue_id=rs.getInt("conceptacct_id");
				int c_elementvalue2_id=rs.getInt("conceptacct2_id");
				String accountsign=rs.getString("accountsign");
				BigDecimal amount=rs.getBigDecimal("amount");
				String datatype=rs.getString("datatype");
				int sl=rs.getInt("sl");
				BigDecimal Acct2totalAmt=rs.getBigDecimal("total");
				line=line+10;
				System.out.println("Data inerting."+line);
				//int batchid=createJournalBatch(ad_org_id);
				
				if(journalid>0)
					createJournalLine(journalid, org_id, hr_function_id, hr_functionLine_id, c_elementvalue_id, accountsign, amount,c_elementvalue2_id,sl,Acct2totalAmt,datatype);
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
	Timestamp docDate=new Timestamp(System.currentTimeMillis());


	private int createJournalBatch(int ad_org_id)
	{
		MJournalBatch batch=new MJournalBatch(getCtx(), 0, get_TrxName());
		batch.setAD_Org_ID(ad_org_id);
		batch.setC_Period_ID(c_period_id);
		batch.setDateAcct(periodEndDate);
		batch.setDateDoc(docDate);
		batch.setDescription("Payroll salary for the period: "+periodName);
		
		batch.setPostingType("A"); //Actual
		batch.setDocStatus("DR");
		batch.setDocAction("CO");
		batch.setGL_Category_ID(1000000); //standard
		batch.setC_Currency_ID(322); //BDT
		batch.setC_DocType_ID(1000001); //GL Journal Batch
		batch.save();
		int batch_id=batch.get_ID();
		return batch_id;
	}
	
	private int createJournal(int batchid, int ad_org_id)
	{
		MJournal journal=new MJournal(getCtx(), 0, get_TrxName());
		journal.setGL_JournalBatch_ID(batchid);
		journal.setAD_Org_ID(ad_org_id);
		journal.setC_Period_ID(c_period_id);
		journal.setDateAcct(periodEndDate);
		journal.setDateDoc(docDate);
		journal.setDescription("Payroll salary for the period: "+periodName);
		
		journal.setC_AcctSchema_ID(1000000);
		journal.setC_ConversionType_ID(114);
		journal.setDocStatus("DR");
		journal.setDocAction("CO");
		journal.setPostingType("A"); //Actual
		journal.setGL_Category_ID(1000000); //standard
		journal.setC_Currency_ID(322); //BDT
		journal.setC_DocType_ID(1000000); //GL Journal Batch
		journal.save();
		int journal_id=journal.get_ID();
		return journal_id;
	}
	private void createJournalLine(int journalid,int ad_org_id, int hr_function_id, int hr_functionLine_id, int c_elementvalue_id, String accountsign, BigDecimal amount,int c_elementvalue2_id,int sl,BigDecimal Acct2totalAmt, String datatype)
	{
		MJournalLine journalLine=new MJournalLine(getCtx(), 0, get_TrxName());
		journalLine.setGL_Journal_ID(journalid);
		journalLine.setAD_Org_ID(ad_org_id);
		journalLine.setDateAcct(periodEndDate);
		//journalLine.setHR_Employee_Function_ID(hr_function_id);
		journalLine.setUser1_ID(hr_functionLine_id);
		journalLine.setDescription("Payroll salary for the period: "+periodName);
		journalLine.setC_Currency_ID(322); //BDT
		journalLine.setC_ConversionType_ID(114);
		journalLine.setAccount_ID(c_elementvalue_id);
		///journalLine.setLine(line);
		if(accountsign.equals("D"))
		{
			journalLine.setAmtAcctDr(amount);
			journalLine.setAmtSourceDr(amount);
		}
		else if(accountsign.equals("C"))
		{
			journalLine.setAmtAcctCr(amount);
			journalLine.setAmtSourceCr(amount);
		}

		journalLine.save();
		
		if(sl==1)
		{
			MJournalLine journalLine1=new MJournalLine(getCtx(), 0, get_TrxName());
			line=line+10;
			journalLine1.setGL_Journal_ID(journalid);
			if(datatype.equals("P"))
			{
				journalLine1.setAD_Org_ID(ad_ParentOrg_id);
			}
			else
			{
				journalLine1.setAD_Org_ID(ad_org_id);
			}
			//journalLine1.setAD_Org_ID(ad_org_id);
			journalLine1.setDateAcct(periodEndDate);
			//journalLine1.setHR_Employee_Function_ID(hr_function_id);
			journalLine1.setUser1_ID(hr_functionLine_id);
			journalLine1.setC_ConversionType_ID(114);
			journalLine1.setDescription("Payroll salary for the period: "+periodName);
			journalLine1.setC_Currency_ID(322); //BDT
			//journalLine1.setAccount_ID(1001661); // 20052006_Payable to Employees
			journalLine1.setAccount_ID(c_elementvalue2_id);
		///	journalLine1.setLine(line);
			if(accountsign.equals("D"))
			{
				journalLine1.setAmtAcctCr(Acct2totalAmt);
				journalLine1.setAmtSourceCr(Acct2totalAmt);
			}
			else if(accountsign.equals("C"))
			{
				journalLine1.setAmtAcctDr(Acct2totalAmt);
				journalLine1.setAmtSourceDr(Acct2totalAmt);
			}
			
			journalLine1.save();
		}
	}

	private int isInvoiceExist(int ad_org_id)
	{	String isprocessed="N";
		String sql="select distinct processed from T_HR_PayrollPostingData where processed='Y' and  hr_period_id="+p_HR_Period_ID+" and ad_org_id="+ad_org_id+"";
		isprocessed=DB.getSQLValueString(get_TrxName(), sql);
		if(isprocessed.equals("Y"))
			return 1;
		else 
			return 0;
	}
	
	private int isJournalExist(int ad_org_id)
	{
		String sql="select gl_journalbatch_id from gl_journalbatch where ad_org_id="+ad_org_id+" and c_period_id="+c_period_id+" and description ilike '%Payroll salary for%'";
		int  batchID=DB.getSQLValue(get_TrxName(), sql);
		if(batchID>0)
			return batchID;
		else 
			return 0;
	}
	
	private int parentOrg_id(int ad_org_id)
	{
		String sql="(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS (\n" + 
				"SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+ad_org_id+" \n" + 
				"UNION\n" + 
				"SELECT org.ad_org_id, org.parent_org_id\n" + 
				"FROM\n" + 
				"    included_ad_orginfo orgr\n" + 
				"    join ad_orginfo org on(orgr.parent_org_id = org.ad_org_id))\n" + 
				"SELECT ad_org_id\n" + 
				"FROM included_ad_orginfo\n" + 
				"WHERE parent_org_id is null)";
		int  parent_org_id=DB.getSQLValue(get_TrxName(), sql);
		if(parent_org_id>0) 
		{
			ad_ParentOrg_id=parent_org_id;
			return parent_org_id;
		}
		else 
			return 0;
	}
	
	private void getPaymentData(int ad_org_id,int invoice_id)
	{
		String sql="select ad_org_id,hr_period_id,c_bankaccount_id,\n"+
				"coalesce(case when c_bankaccount_id is null then (select max(c_cashbook_id) from c_cashbook where ad_org_id=T_HR_PayrollPostingData.ad_org_id) end,0) as c_cashbook_id,"+
				"(select ad_org_id from c_bankAccount where c_bankAccount_id=T_HR_PayrollPostingData.c_bankaccount_id) as c_bankacctorg_id,sum(amount) as payamt\n" + 
				" from T_HR_PayrollPostingData \n" + 
				" where  hr_period_id="+p_HR_Period_ID+" and ad_org_id="+ad_org_id+"\n" + 
				" group by  ad_org_id,hr_period_id,c_bankaccount_id";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int org_id=rs.getInt("ad_org_id");
				int c_bankacctorg_id=rs.getInt("c_bankacctorg_id"); 
				int c_bankacct_id=rs.getInt("c_bankaccount_id");
				int c_cashbook_id=rs.getInt("c_cashbook_id");
				BigDecimal payamt=rs.getBigDecimal("payamt");
				
				System.out.println("Data inerting."+line);
				if(c_bankacct_id>0)
				{
					createPayment(invoice_id,c_bankacctorg_id,c_bankacct_id,payamt);
				}
				else if(c_cashbook_id>0)
				{
					createCashJournal(invoice_id, org_id, c_cashbook_id, payamt);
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
	private void createPayment(int invoice_id, int c_bankacctorg_id, int c_bankacct_id, BigDecimal payamt)
	{
		MPayment pay=new MPayment(getCtx(), 0, get_TrxName());
		pay.setAD_Org_ID(c_bankacctorg_id);
		pay.setC_BankAccount_ID(c_bankacct_id);
		pay.setPayAmt(payamt);
		pay.setC_Invoice_ID(invoice_id);
		pay.setC_BPartner_ID(1001277); //salarypayable
		pay.setDateAcct(periodEndDate);
		pay.setDateTrx(new Timestamp(System.currentTimeMillis()));
		pay.setDescription("Payroll salary for the period: "+periodName);
		pay.setC_Currency_ID(322); //BDT
		pay.setC_DocType_ID(1000009); //AP payment
		pay.setIsOverUnderPayment(true);
		pay.setIsReceipt(false);
		//pay.setVoucherno("1111");
		pay.save();
		int payid=pay.get_ID();
		MPayment payprocess = new MPayment(getCtx(), payid, get_TrxName());
        boolean ok = payprocess.processIt(MPayment.ACTION_Complete);
        boolean invsaved =payprocess.save();
	}
	
	private void createCashJournal(int invoice_id, int org_id, int c_cashbook_id, BigDecimal payamt)
	{
		MCash cash=new MCash(getCtx(), 0, get_TrxName());
		cash.setAD_Org_ID(org_id);
		cash.setC_CashBook_ID(c_cashbook_id);
		cash.setName("salary for the period: "+periodName);
		cash.set_ValueOfColumn("C_BPartner_ID",1001179); //sundryPurchase
		//cash.setC_BPartner_ID(1001179); //sundryPurchase
		cash.setDateAcct(periodEndDate);
		cash.setStatementDate(periodEndDate);
		cash.setDescription("Payroll salary for the period: "+periodName);
		cash.save();
		int cashid=cash.get_ID();
		if(cashid>0)
		{
			int cashlineid=createCashJournalLine(invoice_id, org_id, cashid, payamt);
			if(cashlineid>0)
			{
				MCash payprocess = new MCash(getCtx(), cashid, get_TrxName());
		        boolean ok = payprocess.processIt(MCash.ACTION_Complete); 
			}
		}
	}
	private int createCashJournalLine(int invoice_id, int org_id, int cashid, BigDecimal payamt)
	{
		MCashLine cl=new MCashLine(getCtx(), 0, get_TrxName());
		cl.setAD_Org_ID(org_id);
		cl.setC_Cash_ID(cashid);
		cl.setC_Invoice_ID(invoice_id);
		cl.setAmount(payamt);
		cl.setDescription("Payroll salary for the period: "+periodName);
		cl.setC_Currency_ID(322);
		cl.save();
		int cashline_id=cl.get_ID();
		return cashline_id;
	}
	
	private void processedPostingData(int org_id)
	{
		String sql="update T_HR_PayrollPostingData set processed='Y' where ad_org_id="+org_id+" and hr_period_id="+p_HR_Period_ID+"";
		DB.executeUpdate(sql,get_TrxName());
	}
}
