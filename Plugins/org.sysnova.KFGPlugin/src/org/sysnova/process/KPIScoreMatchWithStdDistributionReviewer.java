package org.eevolution.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.logging.Level;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.AdempiereUserError;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class KPIScoreMatchWithStdDistributionReviewer extends SvrProcess{
	
	
	Timestamp p_DateFrom=null;
	Timestamp p_DateTo=null;
	int p_AD_Org_ID=0;
	int p_HR_Employee_ID=0;
	int totemp=0;
	String p_Empgroup="";
	
	String msg="";
	@Override
	protected void prepare() {

		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)	;
			///else if (name.equals("AD_Org_ID"))
			///	p_AD_Org_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("dd1"))
				p_DateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("dd2"))
				p_DateTo = (Timestamp)para[i].getParameter();
			else if (name.equals("HR_Employee_ID"))
				p_HR_Employee_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("HR_Employee_Group"))
				p_Empgroup = (String)para[i].getParameter();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	}

	@Override
	protected String doIt() throws Exception {

		int userid=Env.getAD_User_ID(getCtx());
		String sqlemp = "select hr_employee_id from hr_employee where isactive='Y' and c_bpartner_id=(select c_bpartner_id from ad_user where ad_user_id="+userid+")";
		int empid=DB.getSQLValue(get_TrxName(), sqlemp);
		
		if (p_HR_Employee_ID>0)
		{
			empid=p_HR_Employee_ID;
		}
		//String sqlapp = "select hr_employeeapraiser_id from T_KPIEmployee where hr_employeeapraiser_id="+empid+" and datefrom between '"+p_DateFrom+"' and '"+p_DateTo+"'";
		String sqlapp = "select hr_employeereviewer_id from T_KPIEmployee where hr_employeereviewer_id="+empid+" and datefrom between '"+p_DateFrom+"' and '"+p_DateTo+"'";
		int reviewerid=DB.getSQLValue(get_TrxName(), sqlapp);
		String sqlapp1 = "select hr_employeereviewer_id from HR_PerformanceEvaluation where hr_employeereviewer_id="+empid+" and DateResponse= '"+p_DateTo+"'::date+1";
		int reviewerid1=DB.getSQLValue(get_TrxName(), sqlapp1);
		if(reviewerid<=0 && reviewerid1<=0)
		{
			addLog (0, null, null, "You are not Reviewer");
			return " ";
		}
		if(reviewerid<=0) reviewerid=reviewerid1;
		
		String sqlAppriserNotDis="Select distinct sum(appaisernotdis) as appaisernotdis \n" + 
				"FROM \n" + 
				"( \n" + 
				"Select distinct hr_employee_id, appaisernotdis \n" + 
				"FROM \n" + 
				"( \n" + 
				"Select emp.hr_employee_id, (case when isdistribute='Y' then 0 else 1 end) as appaisernotdis \n" + 
				"FROM \n" + 
				"	T_KPIEmployee pe \n" + 
				"	JOIN HR_Employee emp on (pe.hr_employee_id = emp.hr_employee_id) \n" + 
				"	where 	emp.isactive='Y' and pe.datefrom between '"+p_DateFrom+"' and '"+p_DateTo+"' \n" + 
				"	and (emp.hr_employee_group = '"+p_Empgroup+"') \n"+ 
				"	and (pe.hr_employeereviewer_id="+reviewerid+" or pe.hr_employeeapraiser_id="+reviewerid+") \n"+
				" \n" + 
				"union \n" + 
				" \n" + 
				"Select emp.hr_employee_id, (case when isdistribute='Y' then 0 else 1 end) as appaisernotdis \n" + 
				"FROM \n" + 
				"	HR_PerformanceEvaluation pe \n" + 
				"	JOIN HR_Employee emp on (pe.hr_employee_id = emp.hr_employee_id) \n" + 
				"	where 	emp.isactive='Y' and pe.DateResponse= '"+p_DateTo+"'::date+1 \n" + 
				"	and (emp.hr_employee_group = '"+p_Empgroup+"') \n"+
				"	and (pe.hr_employeereviewer_id="+reviewerid+" or pe.hr_employeeapraiser_id="+reviewerid+") \n"+
				"	and not exists(select 1 from t_kpiemployee kpi where kpi.hr_employee_id = pe.hr_employee_id and kpi.datefrom='"+p_DateFrom+"') \n" + 
				") as p \n" + 
				") as f";
		int notAppraised=DB.getSQLValue(get_TrxName(), sqlAppriserNotDis);
		if(notAppraised>0)
		{
			addLog (0, null, null, "Appraisers did not follow standard distribution to complete evaluation. Let them complete first.");
			return " ";
		}
		
		int counter=0;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		
		
		
		///String sql="select std55,std44,std33,std22,std11,std00,totalEmp,fee,ee,me,pme,rsi,dme,a,b,c,d,e,f " + 
		String sql="select floor(std5) as std55,ceil(std5) as std5,floor(std4) as std44,ceil(std4) as std4,floor(std3) as std33,ceil(std3) as std3, \n" + 
				"floor(std2) as std22,ceil(std2) as std2,floor(std1) as std11,ceil(std1) as std1,std00,ceil(std0) as std0,totalEmp,fee,ee,me,pme,rsi,dme,a,b,c,d,e,f, \n" + 
				"totalEmp,fee,ee,me,pme,rsi,dme,a,b,c,d,e,f  \n" + 
				"from \n" + 
				"( \n" + 
				"select std5,case when std55>0.5 then round(std5) else floor(std5) end as std55, std4,case when std44>0.5 then round(std4) else floor(std4) end as std44,  \n" + 
				"std3,case when std33>0.5 then round(std3) else floor(std3) end as std33,std2,case when std22>0.5 then round(std2) else floor(std2) end as std22,  \n" + 
				"std1,case when std11>0.5 then round(std1) else floor(std1) end as std11, std0,case when std00>0.5 then round(std0) else floor(std0) end as std00,  \n" + 
				"totalEmp,fee,ee,me,pme,rsi,dme,a,b,c,d,e,f \n" + 
				"from \n" + 
				"( \n" + 
				"select std5,round(std5-(select floor(std5)),1) as std55, std4,round(std4-(select floor(std4)),1) as std44 , \n" + 
				"std3,round(std3-(select floor(std3)),1) as std33,std2,round(std2-(select floor(std2)),1) as std22, \n" + 
				"std1,round(std1-(select floor(std1)),1) as std11,std0,round(std0-(select floor(std0)),1) as std00, \n" + 
				"totalEmp,fee,ee,me,pme,rsi,dme,a,b,c,d,e,f \n" + 
				"from \n" + 
				"( \n" + 
				"select (a/100)*totalEmp as std5, (b/100)*totalEmp as std4,(c/100)*totalEmp as std3, \n" + 
				"(d/100)*totalEmp as std2,(e/100)*totalEmp as std1,(f/100)*totalEmp as std0, \n" + 
				" totalEmp,(FEE) fee,(EE) ee,(ME) me,(PME) pme,(RSI) rsi,(DME) dme,a,b,c,d,e,f \n" + 
				"from \n" + 
				"( \n" + 
				"select sum(totalEmp) totalemp,sum(FEE) FEE,sum(EE) EE,sum(ME) me,sum(PME) pme,sum(RSI) rsi,sum(DME) dme,a,b,c,d,e,f \n" + 
				"from \n" + 
				"( \n" + 
				"Select totalEmp,empid,HR_PerformanceEvaluation_id,egrp \n" + 
				",case when ((finalscore)>=4.8) then count(empid) else 0 end as FEE \n" + 
				",case when ((finalscore)>=4 and (finalscore)<4.8) then count(empid) else 0 end as EE \n" + 
				",case when ((finalscore)>=3 and (finalscore)<4) then count(empid) else 0 end as ME \n" + 
				",case when ((finalscore)>=2 and (finalscore)<3) then count(empid) else 0 end as PME \n" + 
				",case when ((finalscore)>=1 and (finalscore)<2) then count(empid) else 0 end as RSI \n" + 
				",case when finalscore<1 then count(empid) else 0 end as DME \n" + 
				",a,b,c,d,e,f, \n" + 
				"length_of_service \n" + 
				"from \n" + 
				"( \n" + 
				"Select  totalEmp,empid,0 HR_PerformanceEvaluation_id,egrp \n" + 
				",score,totalPoint, \n" + 
				" \n" + 
				//=============by ayesha @ 04jan2024@ for Sales Team Dec issue, 2 rate found 
			//	"(case when egrp = 'NM' then score else (coalesce(((score*(select functional_rate from HR_KPI_EvaluationRate where date1 between '"+p_DateFrom+"'::date and '"+p_DateTo+"'::date))/100),0) \n" +
				"(case when egrp = 'NM' then score else (coalesce(((score*(select functional_rate from HR_KPI_EvaluationRate where date1::date = '"+p_DateTo+"'::date))/100),0) \n" + 
				//end
				"+ \n" + 
				//=============by ayesha @ 04jan2024@ for Sales Team Dec issue, 2 rate found 
			//	"coalesce(((totalPoint*(select behavioral_rate from HR_KPI_EvaluationRate where date1 between '"+p_DateFrom+"'::date and '"+p_DateTo+"'::date))/100),0)) end) as finalscore,a,b,c,d,e,f,length_of_service \n" +
				"coalesce(((totalPoint*(select behavioral_rate from HR_KPI_EvaluationRate where date1::date = '"+p_DateTo+"'::date))/100),0)) end) as finalscore,a,b,c,d,e,f,length_of_service \n" + 
				//end
				"from \n" + 
				"( \n" + 
				//


" ( \n"+
" Select  totalEmp,empid,HR_PerformanceEvaluation_id,egrp,score,a,b,c,d,e,f,length_of_service \n"+
"from \n"+
"(Select  totalEmp,empid,HR_PerformanceEvaluation_id,egrp,score,a,b,c,d,e,f, \n"+
"case when (egrp='NM' and length_of_service<6) then 0 \n"+
"     when (egrp='MT' and length_of_service<6) then 0 else length_of_service end length_of_service \n"+
"from \n"+
"( \n"+
"SELECT distinct \n"+
"	count(emp.value) as totalEmp,emp.value as empid,HR_PerformanceEvaluation_id,hr_employee_group egrp \n"+
"	,pe.totalqty as score, \n"+
" (select a from t_kpiratio where isactive='Y' and dateacct between '"+p_DateFrom+"'::date and  '"+p_DateTo+"'::date) a,\n"+
" (select b from t_kpiratio where isactive='Y' and dateacct between '"+p_DateFrom+"'::date and  '"+p_DateTo+"'::date) b,\n"+
" (select c from t_kpiratio where isactive='Y' and dateacct between '"+p_DateFrom+"'::date and  '"+p_DateTo+"'::date) c, \n"+
" (select d from t_kpiratio where isactive='Y' and dateacct between '"+p_DateFrom+"'::date and  '"+p_DateTo+"'::date) d,\n"+
" (select e from t_kpiratio where isactive='Y' and dateacct between '"+p_DateFrom+"'::date and  '"+p_DateTo+"'::date) e,(select 0) f, \n"+
" (cast(extract (year from age('"+p_DateTo+"'::date+1,max(emp.startdate))) as numeric(10,0))*12) + (cast(extract (month from age('"+p_DateTo+"'::date+1, max(emp.startdate))) as numeric(10,0))) as length_of_service \n"+

"FROM \n"+
"	HR_PerformanceEvaluation pe \n"+
"	JOIN HR_Employee emp on (pe.hr_employee_id = emp.hr_employee_id) \n"+
"	JOIN AD_Org org on (emp.ad_org_id = org.ad_org_id) \n"+
"	JOIN AD_Orginfo oinfo on (oinfo.ad_org_id = org.ad_org_id) \n"+
"	left JOIN AD_Orgtype otype on (otype.AD_OrgType_id = oinfo.AD_OrgType_id) \n"+
"	JOIN HR_Department dep on (emp.hr_department_id = dep.hr_department_id) \n"+
"	JOIN HR_Job job on (emp.hr_job_id = job.hr_job_id) \n"+
"where   emp.isactive='Y' \n"+
"	and pe.DateResponse= '"+p_DateTo+"'::date+1 \n"+
"		and not exists(select 1 from t_kpiemployee kpi where kpi.hr_employee_id = pe.hr_employee_id and kpi.datefrom='"+p_DateFrom+"') \n"+
"   and (pe.hr_employeereviewer_id="+reviewerid+" or pe.hr_employeeapraiser_id="+reviewerid+") \n"+
"   and (emp.hr_employee_group = '"+p_Empgroup+"') \n"+
"group by emp.value,HR_PerformanceEvaluation_id,hr_employee_group,emp.value \n"+
") as p \n"+
") as q where (length_of_service>=6) \n"+
") \n"+
"union \n"+
				//
				"( \n" + 
				"Select  totalEmp,empid,T_KPIEmployee_id,egrp,score,a,b,c,d,e,f,length_of_service \n" + 
				"from \n" + 
				"(Select  totalEmp,empid,T_KPIEmployee_id,egrp,score,a,b,c,d,e,f, \n" + 
				"case when (egrp='NM' and length_of_service<6) then 0 \n" + 
				"     when (egrp='MT' and length_of_service<6) then 0 else length_of_service end length_of_service \n" + 
				"from \n" + 
				"( \n" + 
				"SELECT distinct \n" + 
				" \n" + 
				"	count(emp.value) as totalEmp,emp.value as empid,T_KPIEmployee_id,hr_employee_group egrp \n" + 
				"	,pe.score as score \n" + 
				"	,(select a from t_kpiratio where isactive='Y' and dateacct between '"+p_DateFrom+"'::date and  '"+p_DateTo+"'::date) a \n" + 
				"	,(select b from t_kpiratio where isactive='Y' and dateacct between '"+p_DateFrom+"'::date and  '"+p_DateTo+"'::date) b \n" + 
				"	,(select c from t_kpiratio where isactive='Y' and dateacct between '"+p_DateFrom+"'::date and  '"+p_DateTo+"'::date) c \n" + 
				"	,(select d from t_kpiratio where isactive='Y' and dateacct between '"+p_DateFrom+"'::date and  '"+p_DateTo+"'::date) d \n" + 
				"	,(select e from t_kpiratio where isactive='Y' and dateacct between '"+p_DateFrom+"'::date and  '"+p_DateTo+"'::date) e \n" +
				"	,(select 0) f, \n" + 
				"	(cast(extract (year from age('"+p_DateTo+"'::date+1,max(emp.startdate))) as numeric(10,0))*12) + (cast(extract (month from age('"+p_DateTo+"'::date+1, max(emp.startdate))) as numeric(10,0))) as length_of_service \n" + 
				" \n" + 
				"FROM \n" + 
				"	T_KPIEmployee pe \n" + 
				"	JOIN HR_Employee emp on (pe.hr_employee_id = emp.hr_employee_id) \n" + 
				"	JOIN AD_Org org on (emp.ad_org_id = org.ad_org_id) \n" + 
				"	JOIN AD_Orginfo oinfo on (oinfo.ad_org_id = org.ad_org_id) \n" + 
				"	JOIN HR_Department dep on (emp.hr_department_id = dep.hr_department_id) \n" + 
				"	JOIN HR_Job job on (emp.hr_job_id = job.hr_job_id) \n" + 
				"where   emp.isactive='Y' \n" + 
				"	and pe.datefrom between '"+p_DateFrom+"' and '"+p_DateTo+"' \n" + 
				"	and (pe.hr_employeereviewer_id="+reviewerid+" or pe.hr_employeeapraiser_id="+reviewerid+") \n"+ 
				"   and (emp.hr_employee_group = '"+p_Empgroup+"') \n"+
				"group by emp.value,T_KPIEmployee_id,hr_employee_group \n" + 
				") as p \n" + 
				") as q where (length_of_service>=6) \n" + 
				") \n" + 
				") p \n" + 
				"left join \n" + 
				"( \n" + 
				"Select  org,idno,emp,joind,job,dep,totalPoint \n" + 
				"from \n" + 
				"(Select  org,idno,emp,joind,job,dep,totalPoint,egrp \n" + 
				"from \n" + 
				"( \n" + 
				"Select  org.name as org,hr_employee_group egrp, \n" + 
				"emp.value as idno,emp.name as emp, \n" + 
				"	emp.startdate as joind,job.name as job \n" + 
				"	,dep.name as dep, (case when hr_employee_group = 'NM' then 0 else pe.kpifinalscore end) as totalPoint \n" + 
				"FROM \n" + 
				" \n" + 
				"	T_KPIBehaviour pe \n" + 
				"	JOIN HR_Employee emp on (pe.hr_employee_id = emp.hr_employee_id) \n" + 
				"	JOIN AD_Org org on (emp.ad_org_id = org.ad_org_id) \n" + 
				"	JOIN AD_Orginfo oinfo on (oinfo.ad_org_id = org.ad_org_id) \n" + 
				"	left JOIN AD_Orgtype otype on (otype.AD_OrgType_id = oinfo.AD_OrgType_id) \n" + 
				" \n" + 
				"	JOIN HR_Department dep on (emp.hr_department_id = dep.hr_department_id) \n" + 
				"	JOIN HR_Job job on (emp.hr_job_id = job.hr_job_id) \n" + 
				" \n" + 
				"where 	emp.isactive='Y' \n" + 
				"	and pe.datefrom between '"+p_DateFrom+"' and '"+p_DateTo+"' \n" + 
				//"	and (pe.hr_employeereviewer_id="+reviewerid+" or pe.hr_employeeapraiser_id="+reviewerid+") "+ 
				" and (emp.hr_employee_group = '"+p_Empgroup+"') \n"+
				"order by emp.name \n" + 
				") as p \n" + 
				") as q \n" + 
				"order by emp \n" + 
				") as b on(p.empid=b.idno) \n" + 
				") as f group by totalEmp,empid,HR_PerformanceEvaluation_id,egrp,finalscore,a,b,c,d,e,f,length_of_service \n" + 
				") as ff group by a,b,c,d,e,f \n" + 
				") as p \n" + 
				") as a \n" + 
				") as b \n" + 
				") as f";
		
		
		try {
			stmt = DB.prepareStatement(sql);
			rs = stmt.executeQuery();
			if(rs.next())
			{
			//	"select std55,ceil(std5) as std5,std44,ceil(std4) as std4,std33,ceil(std3) as std3, "+
			//	"std22,ceil(std2) as std2,std11,ceil(std1) as std1,std00,ceil(std0) as std0,totalEmp,fee,
			//	ee,me,pme,rsi,dme,a,b,c,d,e,f, "+
				
				int std55=rs.getInt(1);
				int std5=rs.getInt(2);
				int std44=rs.getInt(3);
				int std4=rs.getInt(4);
				int std33=rs.getInt(5);
				int std3=rs.getInt(6);
				int std22=rs.getInt(7);
				int std2=rs.getInt(8);
				int std11=rs.getInt(9);
				int std1=rs.getInt(10);
				int std00=rs.getInt(11);
				int std0=rs.getInt(12);
				
				int totalEmp=rs.getInt(13);
				int fee=rs.getInt(14);
				int ee=rs.getInt(15);
				int me=rs.getInt(16);
				int pme=rs.getInt(17);
				int rsi=rs.getInt(18);
				int dme=rs.getInt(19);
				int a=rs.getInt(20);
				int b=rs.getInt(21);
				int c=rs.getInt(22);
				int d=rs.getInt(23);
				int e=rs.getInt(24);
				int f=rs.getInt(25);
				
			
			///if(fee>=std55 && fee<=std5)
			if(fee<=std5)
			{
				
				///if(ee>=std44 && ee<=std4)
				if(ee>=std44 && ee<=(std4+std5-fee))
				{
				/*	if(me>=std33 && me<=std3)
					{
						if(pme>=std22 && pme<=std2)
						{
							if(rsi>=std11 && rsi<=std1)
							{
					*/			
								int updated = DB.executeUpdate("update T_KPIEmployee set IsDistributeReviewer='Y' " + 
							
									" where datefrom between '"+p_DateFrom+"' and '"+p_DateTo+"' " + 
									" and hr_employee_id in(select e.hr_employee_id from T_KPIEmployee k " + 
									" join hr_employee e on(k.hr_employee_id=e.hr_employee_id) " + 
									" where e.isactive='Y' and e.hr_employee_group='"+p_Empgroup+"' and datefrom between '"+p_DateFrom+"' and '"+p_DateTo+"' and hr_employeereviewer_id="+reviewerid+")");
							

								int updated1 = DB.executeUpdate("update HR_PerformanceEvaluation set IsDistributeReviewer='Y' " + 
										
									" where DateResponse= '"+p_DateTo+"'::date+1 "+
									" and hr_employee_id in(select e.hr_employee_id from HR_PerformanceEvaluation k " + 
									" join hr_employee e on(k.hr_employee_id=e.hr_employee_id) " + 
									" where e.isactive='Y' and e.hr_employee_group='"+p_Empgroup+"' and DateResponse= '"+p_DateTo+"'::date+1 and hr_employeereviewer_id="+reviewerid+")");
								
								totemp=	updated+updated1;
								msg="Appraisal Completed Successfully.";
								/*
							}
							else
							{

								addLog ("Given rating:5 = "+fee+" ,   Standard = "+std55+" to "+std5);
								addLog ("Given rating:4 = "+ee+" ,    Standard = "+std44+" to "+std4);
								addLog ("Given rating:3 = "+me+" ,    Standard = "+std33+" to "+std3);
								addLog ("Given rating:2 = "+pme+" ,   Standard = "+std22+" to "+std2);
								addLog ("Given rating:1 = "+rsi+" ,   Standard = "+std11+" to "+std1);
								addLog ("Given rating:0 = "+dme);
								
								log.saveError("Warning"," Appraisal not completed");
								throw new AdempiereUserError ("Total Employee:"+totalEmp+" Appraisal not completed, Please follow standard distribution.");

							}
						}
						else
						{

							addLog ("Given rating:5 = "+fee+" ,   Standard = "+std55+" to "+std5);
							addLog ("Given rating:4 = "+ee+" ,    Standard = "+std44+" to "+std4);
							addLog ("Given rating:3 = "+me+" ,    Standard = "+std33+" to "+std3);
							addLog ("Given rating:2 = "+pme+" ,   Standard = "+std22+" to "+std2);
							addLog ("Given rating:1 = "+rsi+" ,   Standard = "+std11+" to "+std1);
							addLog ("Given rating:0 = "+dme);
							
							log.saveError("Warning"," Appraisal not completed");
							throw new AdempiereUserError ("Total Employee:"+totalEmp+" Appraisal not completed, Please follow standard distribution.");

						}
					}
					else
					{

						addLog ("Given rating:5 = "+fee+" ,   Standard = "+std55+" to "+std5);
						addLog ("Given rating:4 = "+ee+" ,    Standard = "+std44+" to "+std4);
						addLog ("Given rating:3 = "+me+" ,    Standard = "+std33+" to "+std3);
						addLog ("Given rating:2 = "+pme+" ,   Standard = "+std22+" to "+std2);
						addLog ("Given rating:1 = "+rsi+" ,   Standard = "+std11+" to "+std1);
						addLog ("Given rating:0 = "+dme);
						
						log.saveError("Warning"," Appraisal not completed");
						throw new AdempiereUserError ("Total Employee:"+totalEmp+" Appraisal not completed, Please follow standard distribution.");

					}
					*/
					
				}
				else
				{

					addLog ("Given rating:5 = "+fee+" ,   Standard = "+std55+" to "+std5);
					addLog ("Given rating:4 = "+ee+" ,    Standard = "+std44+" to "+std4);
				//	addLog ("Given rating:3 = "+me+" ,    Standard = "+std33+" to "+std3);
				//	addLog ("Given rating:2 = "+pme+" ,   Standard = "+std22+" to "+std2);
				//	addLog ("Given rating:1 = "+rsi+" ,   Standard = "+std11+" to "+std1);
					addLog ("Given rating:0 = "+dme);
					
					log.saveError("Warning"," Appraisal not completed");
					throw new AdempiereUserError ("Total Employee:"+totalEmp+" Appraisal not completed, Please follow standard distribution.");

				}
			}
			else
			{

				addLog ("Given rating:5 = "+fee+" ,   Standard = "+std55+" to "+std5);
				addLog ("Given rating:4 = "+ee+" ,    Standard = "+std44+" to "+std4);
			//	addLog ("Given rating:3 = "+me+" ,    Standard = "+std33+" to "+std3);
			//	addLog ("Given rating:2 = "+pme+" ,   Standard = "+std22+" to "+std2);
			//	addLog ("Given rating:1 = "+rsi+" ,   Standard = "+std11+" to "+std1);
				addLog ("Given rating:0 = "+dme);
				
				log.saveError("Warning"," Appraisal not completed");
				throw new AdempiereUserError ("Total Employee:"+totalEmp+" Appraisal not completed, Please follow standard distribution.");

			}
			} else msg="No Employee found.";
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally
		{
			if (rs != null)
			{
				rs.close();
				rs=null;
			}
			if (stmt != null)
			{
				stmt.close();
				stmt=null;
			}
		}
		return msg;
	}
}
