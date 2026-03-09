package org.eevolution.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Vector;
import java.util.logging.Level;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.X_HR_Period;
import org.eevolution.model.X_T_HR_PayrollPostingData;

public class CreatePayrollPostingData  extends SvrProcess {

	private int	p_HR_Period_ID = 0;
	private int	p_AD_Org_ID = 0;

	int line=0;
	//Timestamp periodStartDate=null;
	//Timestamp periodEndDate=null;
	//String periodName="";
	//int c_period_id=0;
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

		/*X_HR_Period period=new X_HR_Period(getCtx(), p_HR_Period_ID, get_TrxName());
		periodStartDate=period.getStartDate();
		periodEndDate=period.getEndDate();
		periodName=period.getName();
		int clientID=Env.getAD_Client_ID(getCtx());*/

	}	//	prepare

	/**
	 * 	Process
	 *	@return message
	 *	@throws Exception
	 */
	
	protected String doIt() throws Exception
	{
		String ext="";
		if(p_AD_Org_ID>0)
			ext=" and ad_org_id="+p_AD_Org_ID+"";
		
		int delete = DB.executeUpdate("DELETE FROM T_HR_PayrollPostingData "
				+ " WHERE hr_period_id="+p_HR_Period_ID+" AND processed='N' "+ext);

		//int totaldata=getData(p_HR_Period_ID);
		
		ArrayList pstingData=getData(p_HR_Period_ID);
		int totaldata = 0;
		int totaldata_notSaved = 0;
		int totalcharge_notSaved = 0;
		boolean isCommit=true;

		if(pstingData != null && pstingData.size() > 0) {
			for(int i=0;i<pstingData.size() && (isCommit == true);i++) {
				Vector line = (Vector)pstingData.get(i);
				int org_id=(Integer)line.get(0);
				int hr_function_id=(Integer)line.get(1);
				int hr_functionLine_id=(Integer)line.get(2);
				int c_charge_id =(Integer)line.get(3);
				int c_bankaccount_id =(Integer)line.get(4);
				BigDecimal amount=(BigDecimal)line.get(5);
				
				if(c_charge_id <= 0) {
					totalcharge_notSaved=totalcharge_notSaved+1;
					continue;
				}
				
				String msg=createData(org_id, hr_function_id, hr_functionLine_id,c_charge_id,c_bankaccount_id,amount);
				
				if(msg.contains("@Error@")) {
					totaldata_notSaved=totaldata_notSaved+1;
					isCommit=false;
				}
				else
					totaldata=totaldata+1;				
			}
		}
		
		String cmm_msg=" Total Data : "+pstingData.size()+" <br> Data Inserted : "+totaldata;	

		if(totalcharge_notSaved > 0)
			 cmm_msg=cmm_msg+" <br> Data Not Inserted Because of No Charge : "+totalcharge_notSaved;	
		
		if(!isCommit)
			cmm_msg="@Error@ : Could Not Save.";
		
		return cmm_msg; //" Data Inserted:"+totaldata;	
	}
	
	private ArrayList getData(int hr_period_id)
	{
		ArrayList alldata=new ArrayList();
		
		String ext="";
		if(p_AD_Org_ID>0)
			ext=" and p.ad_org_id="+p_AD_Org_ID+"";
		
		line=0;
		/*String sql = "select ad_org_id,hr_employee_function_id,hr_employee_functionline_id,c_charge_id,coalesce(c_bankaccount_id,0) as c_bankaccount_id,sum(amount) as amount\n" + 
				"from\n" + 
				"(select ad_org_id,hr_employee_function_id,hr_employee_functionline_id,accountsign,c_charge_id,c_bankaccount_id,sum(amount) as amount\n" + 
				"from(\n" + 
				"SELECT distinct org.ad_org_id,\n" + 
				"e.hr_employee_functionline_id,\n" + 
				"(select hr_employee_function_id from hr_employee_functionline where hr_employee_functionline_id=e.hr_employee_functionline_id) as hr_employee_function_id, \n" + 
				"e.HR_Employee_ID,e.name as emp,c.hr_concept_id,c.name as concept,    \n" + 
				"org.Name as name,    \n" + 
				"c.accountsign,case when c.accountsign='C' then COALESCE(mv.amount,0)*-1 else COALESCE(mv.amount,0) end as amount,    \n" + 
				"p.HR_Process_ID,p.HR_Period_ID,p.HR_Payroll_ID,pd.name as period,    \n" + 
				"case when e.org_id is null then org.ad_org_id else e.org_id end org_id,\n" + 
				//=====Added by shusmita on 2022-06-12 for non-management emp charge
				" 	case 	when (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03') \n" + 
				"		then (select ca.NM_charge_id from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID)\n" + 
				"	else (select ca.c_charge_id from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID) end as c_charge_id, \n" +
				//=====End by shusmita on 2022-06-12 
				//"(select ca.c_charge_id from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID) as c_charge_id,\n" + 
				"case when bk.Name ilike '%Dutch bangla%' then payroll.c_bankAccount1_id\n" + 
				"  when bk.Name ilike '%Islami Bank%' then payroll.c_bankAccount2_id\n" + 
				"  when bk.Name ilike '%BRAC Bank%' then payroll.c_bankAccount3_id\n" + 
				"  when bk.Name ilike '%bKash%' then payroll.c_bankAccount4_id\n" + 
				" end as c_bankaccount_id\n" + 
				"FROM    \n" + 
				"HR_Movement mv    \n" + 
				"JOIN HR_Concept c ON (mv.HR_Concept_ID = c.HR_Concept_ID)    \n" + 
				"JOIN HR_process p ON (mv.HR_Process_ID = p.HR_Process_ID)    \n" + 
				"JOIN HR_Department d ON (mv.HR_Department_ID = d.HR_Department_ID)    \n" + 
				"JOIN HR_Job j ON (mv.HR_Job_ID = j.HR_Job_ID)    \n" + 
				"JOIN HR_Period pd ON (p.HR_Period_ID = pd.HR_Period_ID)    \n" + 
				"JOIN HR_Payroll payroll ON (p.HR_Payroll_ID = payroll.HR_Payroll_ID)    \n" + 
				"JOIN HR_Employee e ON (mv.C_BPartner_ID = e.C_BPartner_ID)    \n" + 
				"JOIN AD_Org org ON (e.AD_Org_ID = org.AD_Org_ID)\n" + 
				"left JOIN c_bp_bankAccount ebk ON (mv.C_BPartner_ID = ebk.C_BPartner_ID)\n" + 
				"left JOIN c_bank bk ON (ebk.c_bank_id = bk.c_bank_id)\n" + 
				"WHERE mv.hr_process_id in(select hr_process_id from hr_process pr where pr.HR_Period_ID = "+hr_period_id+" \n" + 
				") "+ext+"\n" + 
				" and p.ad_org_id not in(select distinct ad_org_id from T_HR_PayrollPostingData where hr_period_id="+hr_period_id+" and processed='Y') \n"+
				") as gross  where c_charge_id is not null    \n" + 
				"group by hr_period_id,ad_org_id,hr_employee_function_id,hr_employee_functionline_id,accountsign,c_charge_id,c_bankaccount_id\n" + 
				"order by ad_org_id,hr_employee_function_id,hr_employee_functionline_id\n" + 
				") as p group by ad_org_id,hr_employee_function_id,hr_employee_functionline_id,c_charge_id,c_bankaccount_id";
		*/
		
		//=====query is modified by shusmita on 2022-06-18
		String sql=" Select 	ad_org_id\n" + 
				"	,(select hr_employee_function_id from hr_employee_functionline where hr_employee_functionline_id=m.hr_employee_functionline_id) as hr_employee_function_id\n" + 
				"	,hr_employee_functionline_id,charge_id\n" + 
				"	,case 	when bank_name ilike '%Dutch bangla%' then (Select payroll.c_bankAccount1_id from HR_Payroll payroll where payroll.HR_Payroll_ID = m.HR_Payroll_ID)\n" + 
				"		when bank_name ilike '%Islami Bank%' then (Select payroll.c_bankAccount2_id from HR_Payroll payroll where payroll.HR_Payroll_ID = m.HR_Payroll_ID)\n" + 
				"		when bank_name ilike '%BRAC Bank%' then (Select payroll.c_bankAccount3_id from HR_Payroll payroll where payroll.HR_Payroll_ID = m.HR_Payroll_ID) \n" + 
				"		when bank_name ilike '%bKash%' then (Select payroll.c_bankAccount4_id from HR_Payroll payroll where payroll.HR_Payroll_ID = m.HR_Payroll_ID) \n" + 
				"	end as bankaccount_id\n" + 
				"	,sum(coalesce(amount,0)) amount\n" + 
				"From\n" + 
				"\n" + 
				"(\n" + 
				"SELECT 	p.ad_org_id\n" + 
				"	,(Select hr_employee_functionline_id from HR_Employee e where mv.C_BPartner_ID = e.C_BPartner_ID) hr_employee_functionline_id\n" + 
				"	,c.hr_concept_id \n" + 
				"	,sum(case when c.accountsign='C' then COALESCE(mv.amount,0)*-1 else COALESCE(mv.amount,0) end) as amount   \n" + 
				"	,p.HR_Payroll_ID\n" + 
				"	,case 	when (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03') \n" + 
				"		then (select ca.NM_charge_id from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID)\n" + 
				"	else (select ca.c_charge_id from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID) end as charge_id\n" + 
				//"	--,mv.HR_Movement_ID,mv.description\n" + 
				"	,(Select max(bk.name) from c_bp_bankAccount ebk,c_bank bk where ebk.c_bank_id = bk.c_bank_id \n" + 
				"	and mv.C_BPartner_ID = ebk.C_BPartner_ID and ebk.isActive='Y' and bk.isActive='Y') as bank_name\n" + 
				"	 \n" + 
				"FROM    HR_Movement mv    \n" + 
				"	JOIN HR_Concept c ON (mv.HR_Concept_ID = c.HR_Concept_ID)    \n" + 
				"	JOIN HR_process p ON (mv.HR_Process_ID = p.HR_Process_ID)    \n" + 
				"	JOIN HR_Job j ON (mv.HR_Job_ID = j.HR_Job_ID)     \n" + 
				"	\n" + 
				"WHERE 	mv.hr_process_id in (select hr_process_id from hr_process pr where pr.HR_Period_ID = "+hr_period_id+") \n" + 
				//"	and p.AD_Org_ID=1000077\n" + 
				ext+
				"	and p.ad_org_id not in(select distinct ad_org_id from T_HR_PayrollPostingData where hr_period_id="+hr_period_id+" and processed='Y') \n" + 
				"\n" + 
				"group by p.ad_org_id,hr_employee_functionline_id,c.hr_concept_id,p.HR_Payroll_ID,bank_name,charge_id\n" + 
				"order by bank_name\n" + 
				") m\n" + 
				//"where charge_id > 0 \n" + 
				"group by ad_org_id,hr_employee_function_id,hr_employee_functionline_id,charge_id,bankaccount_id "
				;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	line=line+1;
				int org_id=rs.getInt("ad_org_id");
				int hr_function_id=rs.getInt("hr_employee_function_id");
				int hr_functionLine_id=rs.getInt("hr_employee_functionline_id");
				int c_charge_id=rs.getInt("charge_id");
				int c_bankaccount_id=rs.getInt("bankaccount_id");
				BigDecimal amount=rs.getBigDecimal("amount");
				//System.out.println("Data inerting."+line);
				//======Added by Shusmita on 2022-06-16
				Vector line = new Vector();
				line.add(org_id);
				line.add(hr_function_id);
				line.add(hr_functionLine_id);
				line.add(c_charge_id);
				line.add(c_bankaccount_id);
				line.add(amount);

				alldata.add(line);
				//=====End by Shusmita
				

				//======Blocked by Shusmita
				//createData(org_id, hr_function_id, hr_functionLine_id,c_charge_id,c_bankaccount_id,amount);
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
		return alldata; //line;
	}

	private String createData(int ad_org_id, int hr_function_id, int hr_functionLine_id, int c_charge_id, int c_bankaccount_id, BigDecimal amount)
	{
		String msg="";
		X_T_HR_PayrollPostingData  pd=new X_T_HR_PayrollPostingData(getCtx(), 0, get_TrxName());
		pd.setAD_Org_ID(ad_org_id);
		pd.setHR_Period_ID(p_HR_Period_ID);
		pd.setHR_Employee_Function_ID(hr_function_id);
		pd.setHR_Employee_FunctionLine_ID(hr_functionLine_id);
		pd.setC_Charge_ID(c_charge_id);
		if(c_bankaccount_id>0)
			pd.setC_BankAccount_ID(c_bankaccount_id);
		pd.setAmount(amount);
		if(!pd.save())
			msg="@Error@ : Not Saved.";
		
		return msg;
	}
}