package org.eevolution.process;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.MHRAttendance;
import org.eevolution.model.X_HR_Attendance;
import org.eevolution.model.X_HR_HOSwSummery;
import org.eevolution.model.X_HR_Period;
/**
 * GetAttendance-Apr16-2014
 * 
 * 
 * @author Priyanka@Sysnova.com
 * updated by shyamal@sysnova.com on 04-06-14
 * updated by shyamal@sysnova.com on 25-06-14 with late leave and half day tour
 * 
 * Issue covered:
 * 1> If employee workingDay+holiday is less than period days then remaining days will set to UnAuthorisedAbsent
 * 2> If employee works on festivalHolidays or weekend then number of workedDays will set to present days and deduct from festivalHoliday or weekend.
 * 3> works half day and take other half day as leave
 * @21oct2024 org wise holiday changes@by ayesha @  c_nonbusinessday ,regexp_split_to_table
*/
public class getAllLocPayrollAttendance extends SvrProcess {

	//@Override
	String RecordType="S";
	static Connection conn=null;
	static PreparedStatement sql1;
	private Timestamp date1;
	private Timestamp date2;
	private int m_AD_Org_ID=0;
	private int m_HR_Period_ID=0;
    
    private String m_Dept="";
    
    int HR_Employee_ID =0;
    
    /*
	 * by ayesha for eid holiday alternate sat 2024-06-27
	 * 2024-06-08 open
	 *	2024-06-15 off
	 * carfew : 
	 * 2024-07-20 off
	 * 2024-07-27 open
	 * 
	 * political issue 
	 * 2025-12-20 off
	 * 2025-12-27 open
	 */
	String extq_forAltSat = "";
	//end
	
	protected void prepare() {
			ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null);
			else if (name.equals("HR_Period_ID"))
				m_HR_Period_ID = para[i].getParameterAsInt();
			else if (name.equals("AD_Org_ID"))
				m_AD_Org_ID =  para[i].getParameterAsInt();
            else if (name.equals("Dept"))
				m_Dept = (String)para[i].getParameter();
            else  if (name.equals("HR_Employee_ID"))
				HR_Employee_ID = (Integer)para[i].getParameterAsInt();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		 
	    }
		
		X_HR_Period pd=new X_HR_Period(getCtx(), m_HR_Period_ID, get_TrxName());
		
		date1=pd.getStartDate();
		date2=pd.getEndDate();
        
        if(m_Dept!="")
		{
			m_Dept=" and dept='"+m_Dept+"' ";
		}
	}

	@Override
	protected String doIt() throws Exception {
		// TODO Auto-generated method stubWorking_Days
		int count=getDataCard();
		
		String msg ="completed";
		return msg+"-Inserting records:"+count;
	}
	
	private int getDataCard() throws SQLException, ParseException {
		int count=0;
		String sql="select distinct work_no from HR_HOSwSummery where trunc(minentry) between '"+date1+"' and '"+date2+"' "+m_Dept+" order by work_no"; ///and work_no='1219482'
		if(m_AD_Org_ID>0)
		{
			sql="select distinct work_no from HR_HOSwSummery "
					+" join HR_Employee e on(work_no=e.value) "
					+" where (e.ad_org_id="+m_AD_Org_ID+" or e.org_id="+m_AD_Org_ID+") and trunc(minentry) between '"+date1+"' and '"+date2+"' "+m_Dept+" order by work_no"; 

		}
		
		if(HR_Employee_ID > 0) {
			
			sql="select distinct work_no from HR_HOSwSummery "
					+" join HR_Employee e on(work_no=e.value) "
					+" where e.HR_Employee_ID = "+HR_Employee_ID
					+ " and trunc(minentry) between '"+date1+"' and '"+date2+"' "+m_Dept+" order by work_no"; 

		}
		
		PreparedStatement stmt = null;
		ResultSet rset=null;
		try{
		stmt = DB.prepareStatement(sql, get_TrxName());
		rset = stmt.executeQuery();
		while(rset.next())
		{
			String work_no=rset.getString(1);
			Update_HRAttenndance(work_no,date1);
			count++;
		}
			
		System.out.println(count + " rows are inserted HR_HOSwSummery table");
		System.out.println("completed");
		}catch (Exception e) {
			// TODO: handle exception
		}
		finally{
			if(rset != null) rset.close();
			if (stmt!=null) stmt.close();
		}
		return count;
		}

	@SuppressWarnings("deprecation")
	private void Update_HRAttenndance(String work_no, Timestamp minentry) throws SQLException {

		int AttendanceID=0;
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt=null;
		ResultSet rs=null;
		///ResultSet rs1=null;
		Integer HR_Period_ID = 0;
		Timestamp startdate = null;
		Timestamp enddate = null;
		Integer HR_Employee_ID = 0;
		Integer AD_Org_ID = 0;
		Integer empAD_Org_ID = 0;
		BigDecimal present = Env.ZERO;
		boolean active = true;
		int HR_Attendance_ID = 0;
		BigDecimal fday = Env.ZERO;
		BigDecimal sday = Env.ZERO;
		BigDecimal esday = Env.ZERO;
		BigDecimal count = Env.ZERO;
		BigDecimal halfday = new BigDecimal(.5);
		BigDecimal plv = Env.ZERO;
		BigDecimal hday = Env.ZERO;
		BigDecimal hdayp = Env.ZERO;
		BigDecimal FHS = Env.ZERO;
		BigDecimal BLVCnt = Env.ZERO;
		BigDecimal lvOnFH = Env.ZERO;
		PreparedStatement pstmt2=null;
		BigDecimal weekendLeave = Env.ZERO; //by ayesha @27Nov2023@

		BigDecimal totPeriodDays=Env.ZERO;
		
		BigDecimal rosterWeekend=Env.ZERO;
		
		
		boolean isregionalEmp=isregionalEmp(work_no);
		
		sql = new StringBuffer("");
		sql.append("Select HR_Employee_ID,AD_Org_ID,HR_Job_ID,HR_Department_ID,StartDate,coalesce(org_id,ad_org_id) from hr_employee where value ='"+work_no+"'");
		System.out.println(sql);
	try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			if(rs.next())
			{
				HR_Employee_ID = rs.getInt(1);
				AD_Org_ID = rs.getInt(2);
				empAD_Org_ID =  rs.getInt(6);
			}
		}catch (SQLException e) {
			e.printStackTrace();
		}
		finally
		{
			DB.close(rs,pstmt);
			rs=null;pstmt=null;
		}
		
		
		if(HR_Employee_ID > 0)
		{
			sql = new StringBuffer("");
			
			java.sql.Date      date      = new java.sql.Date(minentry.getTime()); 
			sql.append("SELECT hr_period_id,startdate,enddate from hr_period where '"+date+"' between startdate  and enddate and periodno<=12");
			
			System.out.println(sql);
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
				
			if(rs.next())
			{
				HR_Period_ID = rs.getInt(1);
				startdate = rs.getTimestamp(2);
				enddate = rs.getTimestamp(3);
			}
		}catch (SQLException e) {
			e.printStackTrace();
		}
		finally
		{
			DB.close(rs,pstmt);
			rs=null;pstmt=null;
		}

		if(HR_Period_ID > 0)
			{
			String sqld = ("SELECT HR_Attendance_ID FROM HR_Attendance WHERE HR_EMPLOYEE_ID = '"+HR_Employee_ID+"'"
						+ " AND HR_PERIOD_ID = '"+HR_Period_ID+"'"
						);
			System.out.println(sqld);
			HR_Attendance_ID=DB.getSQLValue(get_TrxName(), sqld);
			
			if(HR_Period_ID>0)
				{
				totPeriodDays=getMonthDays(HR_Period_ID);	
				}
				
			
			//================= new joining by ayesha @23jan2024@ ==============================//
			
			sqld = ("SELECT startdate::date  FROM hr_employee he WHERE he.hr_employee_ID = " + HR_Employee_ID
					+ " and startdate::date between '" + startdate + "' and '" + enddate + "' ");
						
			Timestamp join_date = DB.getSQLValueTS(get_TrxName(), sqld, new Object[] {});
			
			if(join_date != null)
				startdate = join_date;
			
			/////////////////////////////////Attendance count//////////////////////
			sql = new StringBuffer("");
			
			sql.append(" select count(Distinct trunc(minentry)) from HR_HOSwSummery"+
					   " where   trunc(minentry) "+
					   " between '"+startdate+"'  and '"+enddate+"'"+
					   " and work_no = '"+work_no+"'"+
					   " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'");
				
			
			System.out.println(sql);
			present=DB.getSQLValueBD(get_TrxName(), sql.toString());
			if(present==null) 
				present=Env.ZERO;
			
			//blocked & new query for HDA @07Dec2023@By Ayesha
			/**
			 * added by shyamal on 18-08-14: when card punch is after 12 then point will .5 day late 
			 * and .5 day leave is not entered in the system
			 * then present=.5 and unAuthabsent=.5
			 * when .5 day leave entry will entered entry will update automatically
			 * then .5 will present and .5 will available in leave.
			
			String sqlHDLP=" select coalesce(sum(point),0) from HR_HOSwSummery"+
			   " where   trunc(minentry) "+
			   " between '"+startdate+"'  and '"+enddate+"'"+
			   " and work_no = '"+work_no+"'"+
			   " and point=0.5";
			BigDecimal HDLP=DB.getSQLValueBD(get_TrxName(), sqlHDLP);
			if(HDLP==null) HDLP=Env.ZERO;
			present=present.subtract(HDLP);
			
			//end added by shyamal on 18-08-14:
		
			 */
			
			String sqlHDLP="select "
					+ "	coalesce (sum(HDAcnt),0) totHDAcnt "
					+ "from "
					+ "( "
					+ "select  "
					+ "	case  "
					+ "		when  "
					+ "			leaveExists ='N' and intime < intime_forlate  "
					+ "			and ((case when late_duration is null then 0 else split_part(late_duration::text,':',1)::int end)::int>=3 " // after 3 hours of In time 
					+ "			and (case when late_duration is null then 0 else split_part(late_duration::text,':',2)::int end)::int>=1 "  // after 3 hours  1 minute of In time 
					+ "			) "
					+ "		then 0.5 "
					+ "  when  (leaveExists ='N' and wktime < 6)   then 0.5   "
					+ "		else 0 end HDAcnt "
					+ "from "
					+ "( "
					+ "select Distinct  "
					+ "	1 as a,hrs.work_no "
					+ "	,trunc(hrs.minentry) as d2,hrs.late,hrs.maxentry,hrs.minentry "
					+ "	,hrs.point,hrs.remarks,hre.intime::time,hre.outtime::time "
					+ "	,(case when (late = 'Yes' or late = 'No') then hrs.work_no end) as latework_no "
					+ "	,(select name from ad_org where ad_org_id=hre.ad_org_id  fetch first row only ) as org "
					+ "	,to_char( trunc(hrs.minentry)::date, 'day') as dname, hrs.minentry datesl,hre.hr_employee_id "
					+ "	, case when ((select COUNT(r.hr_employee_id) from t_hr_roster r "
					+ "				join hr_employee as e on (r.hr_employee_id=e.hr_employee_id) "
					+ "				where e.value=hrs.work_no and trunc(r.date1) = trunc(hrs.minentry)  )>0)  "
					+ "			then 'Y' else 'N' end isRoster "
					+ "	,case when ((select COUNT(r.hr_employee_id) from t_hr_roster r "
					+ "				join hr_employee as e on (r.hr_employee_id=e.hr_employee_id) "
					+ "				where e.value=hrs.work_no and trunc(r.date1) = trunc(hrs.minentry)  )>0)  "
					+ "			then  "
					+ "			 ((select starttime::time as sftstarttime from t_hr_roster r "
					+ "			 		join hr_employee e on(r.hr_employee_id=e.hr_employee_id) "
					+ "			 		join t_hr_shift s on(r.t_hr_shift_id=s.t_hr_shift_id) "
					+ "					where e.value=hrs.work_no and trunc(date1)= trunc(hrs.minentry)  "
					+ "					and r.t_hr_shift_id not in(select t_hr_shift_id from t_hr_shift where trim(value)='W')  fetch first row only ) "
					+ "			 	+ interval '1 min' "
					+ "				)  "
					+ "			else "
					+ "			((select intime from hr_employee where value=hrs.work_no  fetch first row only )+ interval '1 min') "
					+ "			end intime_forLate "
					+ "	, case when ((select COUNT(r.hr_employee_id) from t_hr_roster r "
					+ "				join hr_employee as e on (r.hr_employee_id=e.hr_employee_id) "
					+ "				where e.value=hrs.work_no and trunc(r.date1) = trunc(hrs.minentry)  )>0)  "
					+ "			then  "
					+ "			age(hrs.minentry,cast(to_char(hrs.minentry,'YYYY-MM-DD')|| ' ' || "
					+ "		 	( "
					+ "		 		(select starttime::time as sftstarttime from t_hr_roster r "
					+ "		 		join hr_employee e on(r.hr_employee_id=e.hr_employee_id) "
					+ "		 		join t_hr_shift s on(r.t_hr_shift_id=s.t_hr_shift_id) "
					+ "				where e.value=hrs.work_no and trunc(date1)= trunc(hrs.minentry) "
					+ "				and r.t_hr_shift_id not in(select t_hr_shift_id from t_hr_shift where trim(value)='W')  fetch first row only ) "
					+ "				+ "
					+ "		 		interval '1 min') as timestamp)):: time "
					+ "		 else "
					+ "		 age(hrs.minentry,cast(to_char(hrs.minentry,'YYYY-MM-DD')|| ' '  "
					+ "		|| ((select intime from hr_employee where value=hrs.work_no  fetch first row only )+ interval '1 min') as timestamp)):: time "
					+ "		 end late_duration "
					+ "		 , case when ("
					+ ""
					+ " SELECT "
					+ "	   distinct 1 "
					+ "FROM "
					+ "    hr_history hh "
					+ "WHERE "
					+ "    hh.type = 'V' and hh.processed ='Y' "
					+ "    AND hr_employee_id =  "+HR_Employee_ID
					+ "   	AND trunc(hrs.minentry)  BETWEEN servicedate::date AND (servicedate+ (hh.leavetaken-1))::date"
					+ " 		and (hh.LeaveType like '%LV%' or  hh.LeaveType like '%MAL%' or hh.LeaveType like '%OL%')  "
					+ "			) > 0 then 'Y' else 'N' end leaveExists "
					+ " , split_part(age(hrs.maxentry,hrs.minentry):: time::text,':',1)::int wktime "
					+ "from hr_hoswsummery as hrs "
					+ "join hr_employee as hre on (hrs.work_no = hre.value) "
					+ "where hre.hr_employee_id = "+HR_Employee_ID+" "
					+ "and (cast(minentry as date) between '"+startdate+"' and '"+enddate+"') "
					+ "and late like 'Yes' "
					+ "and late not like '%LV%' and  late not like '%MAL%' and late not like '%OL%' "
					+ "order by minentry "
					+ ") attnData "
					+ "union all "
					+ "  select "
					+ "	case  "
					+ "		when  "
					+ "			leaveExists ='N' "
					+ "		then HDAcnt  "
					+ "		else 0 end HDAcnt "
					+ " from "
					+ "(select  "
					+ "	case 		 "
					+ "		when  hrs.minentry is null  then 0.5  "
					+ "		when  hrs.maxentry is null  then 0.5  "
					+ "		when  hrs.minentry = hrs.maxentry  then 0.5  "
					+ "		when  "
					+ "		   split_part(age(hrs.maxentry,hrs.minentry):: time::text,':',1)::int < 6   "
					+ "		    then 0.5 "
					+ "		else 0 "
					+ "	  end HDAcnt"
					+ "		 , case when ("
					+ " SELECT "
					+ "	   distinct 1 "
					+ "FROM "
					+ "    hr_history hh "
					+ "WHERE "
					+ "    hh.type = 'V' and hh.processed ='Y' "
					+ "    AND hr_employee_id =  "+HR_Employee_ID
					+ "   	AND trunc(hrs.minentry)  BETWEEN servicedate::date AND (servicedate+ (hh.leavetaken-1))::date"
					+ " 		and (hh.LeaveType like '%LV%' or  hh.LeaveType like '%MAL%' or hh.LeaveType like '%OL%')  "
					+ " ) > 0 then 'Y' else 'N' end leaveExists "
					+ "from  "
					+ "	hr_hoswsummery as hrs "
					+ "	join hr_employee as hre on (hrs.work_no = hre.value) "
					+ "where  "
					+ "	hre.hr_employee_id = "+HR_Employee_ID+" "
					+ "	and (cast(minentry as date) between '"+startdate+"' and '"+enddate+"') "
					+ "	and late not like 'Yes' "
					+ "	and late not like '%LV%' and  late not like '%MAL%' and late not like '%OL%' "
					+ "order by  "
					+ "	minentry	 "
					+ ") othersHDA  "
					+ ") HDAdata "
					+ " "
					+ "";
			
			BigDecimal HDLP=DB.getSQLValueBD(get_TrxName(), sqlHDLP);
			if(HDLP==null) HDLP=Env.ZERO;
			present=present.subtract(HDLP);
			//end
			
			/**
			 * Returns number of Friday  of a period 
			 */
			
			sql = new StringBuffer("");
			sql.append("(Select count(dname) as wend"+
					" from "+
					" (select to_char(((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date), 'day') as dname"+
					" ,((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date) as dayn"+
					" )as a"+
					" where a.dname= 'friday   ')"
					);

			System.out.println("Friday Count: " +sql);
			
			fday=DB.getSQLValueBD(get_TrxName(), sql.toString());
			if(fday==null) fday=Env.ZERO;
			
			/**
			 * Returns number of Friday  worked or tour  and deduct from total number of Friday and increase total present days.
			 */
			
			sql = new StringBuffer("");
			sql.append(" select sum(h) as fridaylieu"+
					   " from ( select 1 as a,hr_employee_id," +
					   " case when (late != 'Tour' and cast(late as int) >= 6) then 1 when late= 'Tour' then 1 else .5 end as h "+
					   " from ( select late as late,hr_employee_id,to_char(minentry,'day'),minentry"+
					   " from  hr_hoswsummery as hrs"+
					   " left join hr_employee as hre on (hrs.work_no = hre.value)"+
					   " join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"+
					   " join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"+
					   " where (hre.hr_employee_id = '"+HR_Employee_ID+"') and"+
					   " (trunc(minentry) between '"+startdate+"'  and '"+enddate+"')"+
					   " and late != 'Yes' and late != 'No'and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'"+
					   " and to_char(minentry,'day') like '%friday%')as f)as f1"+
					   " ");
			System.out.println("Query: " +sql);
			count = DB.getSQLValueBD(get_TrxName(), sql.toString());
			if(count==null) count=Env.ZERO;
			fday = fday.subtract(count);
			
			/**Lue Issue code added by shyamal on 22-07-14: when 2 friday present but worked for 1.5 days lue,
			 * In this case deducted 2 friday from present and add 1.5 day in present 
			 i.e: present = presentDays-lueDays+workedOnlueDays
			*/	
				if(count.compareTo(Env.ZERO)==1){
					present=present.subtract(count.setScale(0, RoundingMode.HALF_UP)).add(count);
				}
				//end shyamal

			/////////////////////////end friday//////////////////////////////
				
			////weenend for roster Duty////
				
				String sqlWeekend="select count(*)::numeric weekend from t_hr_roster "
						+ " where hr_employee_id="+HR_Employee_ID+" " 
					//	+ " and date1 between '"+startdate+"' and '"+enddate+"' "
						+ " and trunc(date1) between '"+startdate+"' and '"+enddate+"' " //by ayesha @22nov2023@
						+ " and t_hr_shift_id in(select t_hr_shift_id from t_hr_shift where value='W')";
				
				rosterWeekend=DB.getSQLValueBD(get_TrxName(), sqlWeekend);
				if(rosterWeekend==null) rosterWeekend=Env.ZERO;
				
				if(rosterWeekend.compareTo(Env.ZERO)==1)
				{
					fday=rosterWeekend;
				}

			///end roster Duty
				
				/*
				 * by ayesha for roster employee --> friday  
				 * if no weekend found removed Friday count 
				 */
				BigDecimal rosterWeekend_workingDays =Env.ZERO;
				boolean roster= IsRoster(HR_Employee_ID,startdate,enddate);
				 if(roster) {
					 if(rosterWeekend.compareTo(Env.ZERO) != 1) {
						 fday=Env.ZERO;
					 }else {
						 //working roster weekend days
						 sql = new StringBuffer("");
							sql.append(" select sum(h) as weekendlieu"+
									   " from "
									   + "( select 1 as a,hr_employee_id," +
									   " case when (late != 'Tour' and cast(late as int) >= 6) then 1 when late= 'Tour' then 1 else .5 end as h "+
									   " from "
									   + "( select late as late,hr_employee_id,to_char(minentry,'day'),minentry"+
									   " from  hr_hoswsummery as hrs"+
									   " left join hr_employee as hre on (hrs.work_no = hre.value)"+
									   " join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"+
									   " join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"+
									   " where (hre.hr_employee_id = '"+HR_Employee_ID+"') and"+
									   " (trunc(minentry) between '"+startdate+"'  and '"+enddate+"')"+
									   " and late != 'Yes' and late != 'No'and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'"+
									   " and  trunc(minentry) in "
									   + "("
									   +" select trunc(date1) weekenddays from t_hr_roster "
										+ " where hr_employee_id="+HR_Employee_ID+" " 
										+ " and trunc(date1) between '"+startdate+"' and '"+enddate+"' " 
										+ " and t_hr_shift_id in(select t_hr_shift_id from t_hr_shift where value='W')"
										+" )"
									   + " )as f"
									   + " )as f1"+
									   " ");
							System.out.println("Query: " +sql);
							rosterWeekend_workingDays = DB.getSQLValueBD(get_TrxName(), sql.toString());
							if(rosterWeekend_workingDays==null)
								rosterWeekend_workingDays=Env.ZERO;
							else
								fday = fday.subtract(rosterWeekend_workingDays);
						 
						 //end
					 }
				 }
				 
				//end
			
			/**
			 * Returns number of half day worked when another half day is leave of a full working day 
			 */
			
			sql = new StringBuffer("");
			sql.append("  select sum(COALESCE(plv,0)) as plv "+ 
					   " from ( select (cast(count(minentry)as float)/4 ) as plv,hr_employee_id"+ 
					   " from ( select work_no,hr_employee_id,trunc(minentry) as minentry ,"+
					   " count(case when (late  like '%LV%' or late like '%MAL%' or late like '%OL%') then 'LV' else late end)late"+  //add by shyamal escape 2 lv on same date
					   " from hr_hoswsummery as hrs"+
					   " join hr_employee as hre on (hrs.work_no = hre.value)"+
					   " join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"+
					   " join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"+
					   " where (hre.hr_employee_id = '"+HR_Employee_ID+"') "+
					   " and (late  like '%LV%' or late like '%Yes%' or late like '%No%' or  late like '%MAL%' or late like '%OL%' ) "+
					   " and (trunc(minentry) between '"+startdate+"' and '"+enddate+"')"+
					   " group by work_no,hr_employee_id,minentry having count(late)<2 "+  //add by shyamal escape 2 lv on same date
					   " order by work_no,minentry)as d"+
					   " group by minentry,hr_employee_id"+
					   " having count(minentry) > 1) as d1"+
					   " ");
			System.out.println("Query: " +sql);
			plv = DB.getSQLValueBD(get_TrxName(), sql.toString());
			if(plv != null && plv.compareTo(Env.ZERO) == 1)
				present = present.subtract(plv);
			
			////////////////////////////end//////////////////////////////////////
	
		if(isregionalEmp)
		{
			/**
			 * Returns number of weekend Saturday  of a period 
			 */
			
			/*
			 * by ayesha for eid holiday alternate sat 2024-06-27
			 */			
			String sql_jun2024period = "SELECT hr_period_id,startdate,enddate from hr_period where '2024-06-01'"
					+ " between startdate  and enddate and periodno<=12";
			int jun2024period_ID = DB.getSQLValue(get_TrxName(), sql_jun2024period);
			
			String sql_jul2024period = "SELECT hr_period_id,startdate,enddate from hr_period where '2024-07-01'"
					+ " between startdate  and enddate and periodno<=12";
			int jul2024period_ID = DB.getSQLValue(get_TrxName(), sql_jul2024period);
			//
			String sql_dec2025period = "SELECT hr_period_id,startdate,enddate from hr_period where '2025-12-01'"
					+ " between startdate  and enddate and periodno<=12";
			int dec2025period_ID = DB.getSQLValue(get_TrxName(), sql_dec2025period);			
			//
			
			//
			if (jun2024period_ID == HR_Period_ID || jul2024period_ID == HR_Period_ID
					|| dec2025period_ID == HR_Period_ID ) {
				extq_forAltSat =  " and dat != '2024-06-08' and dat != '2024-07-27' and dat != '2025-12-27' " //open
						+ " union "
						+ " select '2024-06-15' "
						+ " union "
						+ " select '2024-07-20' "
						+ " union "
						+ " select '2025-12-20' " //off
						+ " ";
			}
			//end
						
			sql = new StringBuffer("");
			sql.append("(select count(dat) " + 
					"from " + 
					"(Select row_number() over(order by dat) as sl,dname as wend ,dat " + 
					"  from  " + 
					"  (select to_char(((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date), 'day') as dname, " + 
					"  ((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date) as dat " + 
					"  )as a " + 
					"  where a.dname like '%saturday%' " + 
					") as p where sl not in(1,3))"
					);
			
			System.out.println("Saturday Count: " +sql);
			sday=DB.getSQLValueBD(get_TrxName(), sql.toString());
			if(sday==null) sday=Env.ZERO;
			
			/**
			 * Returns number of weekend Saturday Worked of a period. 
			 */

			sql = new StringBuffer("");
			sql.append("select count(dat) as dt from "+
							"(select dat "+
						    " from( select distinct trunc(minentry)::date as dat,work_no  "+ 
						    " from HR_HOSwSummery "+  
						    " where trunc(minentry) between '"+startdate+"' and '"+enddate+"'  "+
						    " and  work_no = '"+work_no+"'"+
						    " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'  "+
						    " and to_char(minentry, 'day') like '%saturday%')as t "+
						    " where dat in(select dat "+
							    "from "+
								"(Select row_number() over(order by dat) as sl,dname as wend ,dat "+
								 "from  "+
								 "(select to_char(((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date), 'day') as dname, "+
								  "((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date) as dat "+
								  ")as a  "+
								  "where a.dname like '%saturday%' "+
								") as p where sl not in(1,3)"
								  //by ayesha for eid holiday alternate sat 2024-06-27
								+extq_forAltSat
								//end
								+ ") "+
						 ") as p");
			
			System.out.println("Emp Saturday Count: " +sql);
			esday=DB.getSQLValueBD(get_TrxName(), sql.toString());
			if(esday==null) esday=Env.ZERO;
			
			sday=sday.subtract(esday);
		}
		
			///////////////////
			
			/**
			 * This query returns number of festival holidays on Saturday.
			 */
			//added on 08-07-14 by shyamal
			///FHS= HolidayOnWeekend(startdate,enddate,HR_Employee_ID,sday,esday);
			FHS= HolidayOnWeekend(startdate,enddate,HR_Employee_ID,work_no,empAD_Org_ID);
			//BLVCnt=bridgeLeave(startdate, enddate, HR_Employee_ID);
			weekendLeave = leaveonWeekend(startdate,enddate,HR_Employee_ID,work_no,roster,isregionalEmp);
			lvOnFH=leaveOnFestivalHoliday(startdate, enddate, HR_Employee_ID,empAD_Org_ID);
			 //end added on 08-07-14	
			/**
			 * This query returns number of festival holidays within the period except Friday.
			 */
			
			sql = new StringBuffer("");
			sql.append(" select count(day) as hday from"+
					   " (select 1 as a,name as hday,date1,to_char(date1, 'day') as day"+
					   " from c_nonbusinessday"+
					   " where (trunc(date1) between '"+startdate+"'  and '"+enddate+"')"+
					   "  and ("+empAD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"
					   + " )as h "+ //where h.day not like '%friday%'"+
					   " group by h.a");
			
			System.out.println("hday Count: " +sql);
			hday=DB.getSQLValueBD(get_TrxName(), sql.toString());
			if(hday==null) hday=Env.ZERO;

			if(hday!= Env.ZERO)
			{
			
				/**
				 * It will return number of days work on Festival holiday
				 * These days will deduct from festival holiday and number of present days will increase and save in hr_attendance.  
				 */

				sql = new StringBuffer("");
				sql.append(" select sum(h) as hdaylieu"+
						" from ( select 1 as a,hr_employee_id,case when cast(late as int) >= 6 then 1 else .5 end as h"+
						" from ( select late as late,hr_employee_id,to_char(minentry,'day'),minentry"+
						" from  hr_hoswsummery as hrs"+
						" left join hr_employee as hre on (hrs.work_no = hre.value)"+
						" join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"+
						" join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"+
						" where (hre.hr_employee_id = '"+HR_Employee_ID+"') and"+
						" (trunc(minentry) between '"+startdate+"'  and '"+enddate+"')"+
						" and late != 'Yes' and late != 'No' and late not like '%LV%' and  late not like '%MAL%' and late not like '%Tour%' and late not like '%OL%'"+
						//" and to_char(minentry,'day') not like '%friday%'"
						/*
						 * by ayesha @holiday from calender@22November2023
						 */
						 " and trunc(minentry)  in  "
						+ " 	( select date1  "
						+ " 	from c_nonbusinessday "
						+ " 	where (trunc(date1) between '"+startdate+"' and '"+enddate+"' ) "
						+"  and ("+empAD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"
						+ "	) "
						//end
						+ ")as f)as f1"+
						" ");
				System.out.println("Query: " +sql);
				hdayp=DB.getSQLValueBD(get_TrxName(), sql.toString());
				if(hdayp==null) hdayp=Env.ZERO;
				
				////////////////////////end/////////////////////////////////////
			}
			if (AD_Org_ID != 1000125) //without toon bangla
			{
			///	sday = sday.divide(new BigDecimal(2));
			///	esday = esday.divide(new BigDecimal(2));
			///	present = present.subtract(esday);
			}
			
			if(HR_Attendance_ID > 0)
			{
				X_HR_Attendance HRAttendance = new X_HR_Attendance(getCtx(),HR_Attendance_ID,get_TrxName());
				//MHRAttendance HRAttendance = new MHRAttendance(getCtx(),HR_Attendance_ID,get_TrxName());
				AttendanceID=HRAttendance.getHR_Attendance_ID();
				System.out.println("object created");
				if (!HRAttendance.isProcessed()) //priyanka,May 8
				{
				HRAttendance.setPresent(present);
				
				if(rosterWeekend.compareTo(Env.ZERO)==1)
				{
					HRAttendance.setWeeklyHoliday(fday.subtract(weekendLeave).subtract(FHS)); //.subtract(FHS) by ayesha
					HRAttendance.setFestivalHoliday((hday.subtract(hdayp)).subtract(lvOnFH));
					HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add(fday.subtract(weekendLeave).subtract(FHS)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				}
				else
				{
					HRAttendance.setWeeklyHoliday((fday.subtract(weekendLeave).add(sday)).subtract(FHS).subtract(BLVCnt));
					HRAttendance.setFestivalHoliday((hday.subtract(hdayp)).subtract(lvOnFH));
					HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add((fday.subtract(weekendLeave).add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				}
				BigDecimal totaldays=present.add((fday.subtract(weekendLeave).add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH)).add(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave()).add(HRAttendance.getMaternityLeave()).add(HRAttendance.getMedicalLeave()).add(HRAttendance.getOtherLeave1()).add(HRAttendance.getOtherLeave2()));
				//HRAttendance.setDay(totaldays);
				
				//========== totaldays
				BigDecimal sum = Env.ZERO;
		    	sum = HRAttendance.getPresent().add(HRAttendance.getOtherLeave1())
		    			.add(HRAttendance.getOtherLeave2()).add(HRAttendance.getAnnualLeave())
		    			.add(HRAttendance.getCasualLeave()).add(HRAttendance.getMaternityLeave())
		    			.add(HRAttendance.getFestivalHoliday()).add(HRAttendance.getMedicalLeave())
		    			.add(HRAttendance.getUnauthorizedAbsent())
		    			.add(HRAttendance.getWeeklyHoliday());
		    	HRAttendance.setDay(sum);
		    	//end
		    	
				Boolean is_Save=HRAttendance.save();
				}
			}
			else
			{
				System.out.println("----------Attendance Processing----------");
				X_HR_Attendance HRAttendance = new X_HR_Attendance(getCtx(),0,get_TrxName());
				//MHRAttendance HRAttendance = new MHRAttendance(getCtx(),0,get_TrxName());
				
				HRAttendance.setAD_Org_ID(AD_Org_ID);
				HRAttendance.setIsActive(active);
				HRAttendance.setValue(work_no);
				HRAttendance.setHR_Period_ID(HR_Period_ID);
				HRAttendance.setHR_Employee_ID(HR_Employee_ID);;
				HRAttendance.setProcessing(false);
				HRAttendance.setPresent(present);
				if(rosterWeekend.compareTo(Env.ZERO)==1)
				{
					HRAttendance.setWeeklyHoliday(fday.subtract(weekendLeave).subtract(FHS)); //.subtract(FHS) by ayesha
					HRAttendance.setFestivalHoliday((hday.subtract(hdayp)).subtract(lvOnFH));
					HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add(fday.subtract(weekendLeave).subtract(FHS)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				}
				else
				{
				HRAttendance.setWeeklyHoliday((fday.subtract(weekendLeave).add(sday)).subtract(FHS).subtract(BLVCnt));
				HRAttendance.setFestivalHoliday((hday.subtract(hdayp)).subtract(lvOnFH));
				HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add((fday.subtract(weekendLeave).add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				}
				
				BigDecimal totaldays=present.add((fday.subtract(weekendLeave).add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH)).add(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave()).add(HRAttendance.getMaternityLeave()).add(HRAttendance.getMedicalLeave()).add(HRAttendance.getOtherLeave1()).add(HRAttendance.getOtherLeave2()));
				//HRAttendance.setDay(totaldays);
				
				//========== totaldays
				BigDecimal sum = Env.ZERO;
		    	sum = HRAttendance.getPresent().add(HRAttendance.getOtherLeave1())
		    			.add(HRAttendance.getOtherLeave2()).add(HRAttendance.getAnnualLeave())
		    			.add(HRAttendance.getCasualLeave()).add(HRAttendance.getMaternityLeave())
		    			.add(HRAttendance.getFestivalHoliday()).add(HRAttendance.getMedicalLeave())
		    			.add(HRAttendance.getUnauthorizedAbsent())
		    			.add(HRAttendance.getWeeklyHoliday());
		    	HRAttendance.setDay(sum);
		    	//end
		    	
				Boolean is_Save=HRAttendance.save();
				AttendanceID=HRAttendance.getHR_Attendance_ID();
			}
			}
			else
			{
				System.out.println("No Period is mentioned");
			}
		}
		
		
/**
 * 
 * Code added by shyamal 0n 04-06-14: keep upToDate   hr_hoswsummery and hr_attendance table with leave entry
 * Retrieve all leave entry from hr_history and update hr_attendance table with the leave entry.
 * Delete leave entry from hr_hoswsummery and insert to hr_hoswsummery table.		
 */
	BigDecimal tCLV=Env.ZERO,tALV=Env.ZERO,tMAL=Env.ZERO,tMLV=Env.ZERO,tOLP=Env.ZERO,tOLU=Env.ZERO;		
	if(HR_Period_ID>0){
		
	String sqlLV="select value,servicedate minentry,(((servicedate+round(leavetaken)-1))::timestamp) maxentry,leavetype late,leavetaken,description remark,AD_Org_ID from hr_history where hr_employee_id="+HR_Employee_ID+" and servicedate between '"+startdate+"'  and '"+enddate+"' and type='V' and processed='Y' and leavetype not in('ALL','CLL','ULL') order by servicedate"; 
	PreparedStatement pstmtLV=null;
	ResultSet rsLV=null;
try {
	pstmtLV = DB.prepareStatement(sqlLV, get_TrxName());
	rsLV=pstmtLV.executeQuery();
	Timestamp tempDate=null;
	int d=0;
	while(rsLV.next())
	{
		String value=rsLV.getString(1);
		Timestamp minDate=rsLV.getTimestamp(2);
		Timestamp maxDate=rsLV.getTimestamp(3);
		String leavetype=rsLV.getString(4);
		BigDecimal leave=rsLV.getBigDecimal(5);
		String remark=rsLV.getString(6);
		int AD_Org_ID_ORG=rsLV.getInt(7);
		
		System.out.println(rsLV.getString(1));
		
		if(AttendanceID> 0)
		{
			//X_HR_Attendance HRAttendance = new X_HR_Attendance(getCtx(),AttendanceID,get_TrxName());
			MHRAttendance HRAttendance = new MHRAttendance(getCtx(),AttendanceID,get_TrxName());
			System.out.println("object created");
			if (!HRAttendance.isProcessed())
			{
				if(leavetype.equals("CLV")) {tCLV=tCLV.add(leave); HRAttendance.setCasualLeave(tCLV);}
				else if(leavetype.equals("ALV")) {tALV=tALV.add(leave); HRAttendance.setAnnualLeave(tALV);}
				else if(leavetype.equals("MAL")) {tMAL=tMAL.add(leave); HRAttendance.setMaternityLeave(tMAL);}
				else if(leavetype.equals("MLV")) {tMLV=tMLV.add(leave); HRAttendance.setMedicalLeave(tMLV);}
				else if(leavetype.equals("OLP")) {tOLP=tOLP.add(leave); HRAttendance.setOtherLeave1(tOLP);}
				else if(leavetype.equals("OLU")) {tOLU=tOLU.add(leave); HRAttendance.setOtherLeave2(tOLU);}
				
				//added on 08-07-14
				if(rosterWeekend.compareTo(Env.ZERO)==1)
				{
					HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add(fday.subtract(weekendLeave)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				}
				else
				{
					HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add((fday.subtract(weekendLeave).add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				}
				BigDecimal totaldays=present.add((fday.subtract(weekendLeave).add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH)).add(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave()).add(HRAttendance.getMaternityLeave()).add(HRAttendance.getMedicalLeave()).add(HRAttendance.getOtherLeave1()).add(HRAttendance.getOtherLeave2()));	
				Boolean is_Save=HRAttendance.save();
				AttendanceID=HRAttendance.getHR_Attendance_ID();
			}
		}
	
		if(tempDate==null || (tempDate.compareTo(minDate)!=0)){
		PreparedStatement sqld=DB.prepareStatement("delete from HR_HOSwSummery where minentry='"+minDate+"' and work_no='"+work_no+"' and dept is null and (late like '%LV%' or late like '%MAL%' or late like '%OL%')");
		d=sqld.executeUpdate();
		DB.close(sqld);
		sqld=null;
		tempDate=minDate;
		}
	
		/*
		PreparedStatement sqlInsert = DB.prepareStatement("insert into HR_HOSwSummery
		(work_no,minentry,maxentry,late,remarks) 
		values('"+value+"','"+minDate+"','"+maxDate+"','"+leavetype+"','"+remark+"')");
		int in=sqlInsert.executeUpdate();
		DB.close(sqlInsert);
		sqlInsert=null;
		*/
		
		X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(),0,get_TrxName());
        hosw.setWorkNo(value);
        hosw.setMinentry(minDate);
        hosw.setMaxentry(maxDate);
        hosw.setLate(leavetype);
        hosw.setRemakrs(remark);
        if(!hosw.save()) {
        	 //IsCommit=false; 
        }
		
		}
	}catch (Exception e) {
		e.printStackTrace();
	}finally {
		DB.close(rsLV,pstmtLV);
		rsLV=null;pstmtLV=null;
	}
	}
 
	}



public static final String getDayName(final Timestamp minentry, final java.util.Locale locale)
     {
	      SimpleDateFormat df=new SimpleDateFormat("EEEE",locale);
	      return df.format(minentry);
     }

	 
 
 /** added by shyamal on 20-07-14: This will returns number of days of defined HR_Period.
	 This is added b'cos of 15 days salary processing required 15 days attendance
	 */
private BigDecimal getMonthDays(int HR_Period_ID) 
		{
		     String sql = "SELECT EndDate-StartDate+1 FROM HR_Period WHERE HR_Period_ID = "+HR_Period_ID;
				return new BigDecimal(DB.getSQLValue(get_TrxName(), sql));
		}	 
	 
/// private BigDecimal HolidayOnWeekend(Timestamp startdate,Timestamp enddate,int HR_Employee_ID,BigDecimal sday,BigDecimal esday)

private BigDecimal HolidayOnWeekend(Timestamp startdate,Timestamp enddate,int HR_Employee_ID,String work_no, int AD_Org_ID)
{

	 BigDecimal FHS2=Env.ZERO;
	 String sql = " select date1 as hday from"+
	 			   " (select 1 as a,name as hday,date1,to_char(date1, 'day') as day"+
	 			   " from c_nonbusinessday"+
	 			   " where (trunc(date1) between '"+startdate+"'  and '"+enddate+"')"+
	 			   "  and ("+AD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"+
	 			   " )as h where (h.day like '%saturday%' or h.day like '%friday%')"+
	 			   " ";
	
	 	PreparedStatement pstmt=null;
	 	ResultSet rs=null;
	 try { 	
	 	pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
	 	rs = pstmt.executeQuery();
		if(rs.next())
		{
			Timestamp FHS=rs.getTimestamp(1);
			int day_of_wk=0,week_of_mnt=0;
			 
			if(isregionalEmp(work_no))	
			{
				///getWeekDayAndMonth(FHS);
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(FHS);
				System.out.println(calendar.get(Calendar.DAY_OF_WEEK));
				day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
				System.out.println("Day of the week:" +day_of_wk);
				week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);
				System.out.println("Week of the Month:" +week_of_mnt);
				if(day_of_wk==6 || (day_of_wk==7 && (week_of_mnt==2 || week_of_mnt==4 || week_of_mnt==5)))
				{
					FHS2 = FHS2.add(new BigDecimal(1));
				}
			}
			/*
			 * by ayesha
			 */
			else if(IsRoster(HR_Employee_ID,startdate,enddate)) {
				//check if weekend 
				boolean isWeekeend = isWeekendRoster(HR_Employee_ID,FHS,work_no);
				if(isWeekeend) {
					FHS2 = FHS2.add(new BigDecimal(1)); 
				}				
			}
			//end
			else
			{
				if(day_of_wk==6)
				{
					FHS2 = FHS2.add(new BigDecimal(1));
				}
			}
		}
	}catch (Exception e) {
			
	}finally
	{
		DB.close(rs, pstmt);
		rs=null;pstmt=null;
	}

return FHS2;
 }

//Method added by shyamal on 08-07-14: 	 
private BigDecimal bridgeLeave(Timestamp startdate,Timestamp enddate,int HR_Employee_ID) throws SQLException
{
	/**
	 * This query returns number of festival holidays on Saturday.
	 */
	//added on 08-07-14
	PreparedStatement pstmtBLV=null;
	ResultSet rsBLV=null;
	PreparedStatement pstmtFS=null;
	ResultSet rsFS=null;
	BigDecimal dayCKCnt=Env.ZERO;
	BigDecimal LVCnt2=Env.ZERO;;
	
	String BLVSql="select	servicedate lvStartDate,(servicedate+leavetaken)-1 lvEndDate, leavetaken from hr_history where (trunc(servicedate) between '"+startdate+"'  and '"+enddate+"'  and leavetype not in('ALL','CLL','ULL','MAL') and hr_employee_id="+HR_Employee_ID+" and leavetaken>=3)";
	try{
	pstmtBLV = DB.prepareStatement(BLVSql, null);
	rsBLV = pstmtBLV.executeQuery();
	
	while(rsBLV.next())
	{
		Timestamp  d1= rsBLV.getTimestamp(1);
		Timestamp  d2= rsBLV.getTimestamp(2);
		
		String FriSatSql="select count(day) from(select to_char(((generate_series('"+d1+"', '"+d2+"', '1 day'::interval))::date), 'day') as day) as p where day like '%friday%' or day like '%saturday%'";
		int dayCKCnt1=DB.getSQLValue(null, FriSatSql);
		if(dayCKCnt1==2)
		{
			dayCKCnt=new BigDecimal(1.5);;
			LVCnt2=LVCnt2.add(dayCKCnt);
		}
		
		String sql = " select count(day) as hday from"+
		   " (select 1 as a,name as hday,date1,to_char(date1, 'day') as day"+
		   " from c_nonbusinessday"+
		   " where (trunc(date1) between '"+d1+"'  and '"+d2+"')"+
		   " )as h where h.day like '%saturday%'"+
		   " group by h.a";
		
		int FHSAndBL=DB.getSQLValue(null, sql);
		if(FHSAndBL>0) //FHSAndBL=0;
		{
		
		if(dayCKCnt1==2)
			LVCnt2=LVCnt2.subtract(new BigDecimal(0.5));
		}
	}
	}
	catch (Exception e) {
		// TODO: handle exception
	}
	finally{
	if(pstmtBLV!=null) pstmtBLV.close();
	if(rsBLV != null) rsBLV.close();
	}
	
	return LVCnt2;
	
 }

//Method added by shyamal on 08-07-14: 	 Inprogress
private BigDecimal leaveOnFestivalHoliday_prev_27nov2023(Timestamp startdate,Timestamp enddate,int HR_Employee_ID) throws SQLException
{
	/**
	 * This query returns number of festival holidays on Saturday.
	 */
	//added on 08-07-14
	PreparedStatement pstmtBLV=null;
	ResultSet rsBLV=null;
	BigDecimal LVAndFHCnt=Env.ZERO;;
	BigDecimal LvAndFHCnt1=Env.ZERO;
	BigDecimal LvAndFHOnSaturdayCnt1=Env.ZERO;
	
	String BLVSql="select	servicedate lvStartDate,(servicedate+leavetaken)-1 lvEndDate, leavetaken from hr_history where (trunc(servicedate) between '"+startdate+"'  and '"+enddate+"'  and leavetype not in('ALL','CLL','ULL','MAL') and hr_employee_id="+HR_Employee_ID+" and leavetaken>=3)";
	try{
	pstmtBLV = DB.prepareStatement(BLVSql, null);
	rsBLV = pstmtBLV.executeQuery();
	
	while(rsBLV.next())
	{
		Timestamp  d1= rsBLV.getTimestamp(1);
		Timestamp  d2= rsBLV.getTimestamp(2);
		
		String SqLvAndFH="select count(date1) as num from (select date1,to_char(date1, 'day') as day  from c_nonbusinessday where date1 between '"+d1+"'  and '"+d2+"' and to_char(date1, 'day') not like '%saturday%') as p";
		LvAndFHCnt1=DB.getSQLValueBD(null, SqLvAndFH);
		LVAndFHCnt=LVAndFHCnt.add(LvAndFHCnt1);
		
		String SqlLvAndFHOnSaturday="select count(date1) as num from (select date1,to_char(date1, 'day') as day  from c_nonbusinessday where date1 between '"+d1+"'  and '"+d2+"' and to_char(date1, 'day') like '%saturday%') as p";
		LvAndFHOnSaturdayCnt1=DB.getSQLValueBD(null, SqlLvAndFHOnSaturday);
		if(LvAndFHOnSaturdayCnt1.compareTo(Env.ZERO)==1) 
			///LvAndFHOnSaturdayCnt1=LvAndFHOnSaturdayCnt1;//.divide(new BigDecimal(2));
		LVAndFHCnt=LVAndFHCnt.add(LvAndFHOnSaturdayCnt1);
		
	}
	}
	catch (Exception e) {
		// TODO: handle exception
	}
	finally{
	if(pstmtBLV!=null) pstmtBLV.close();
	if(rsBLV != null) rsBLV.close();
	}
	
	return LVAndFHCnt;
	
 }

private void getWeekDayAndMonth(Timestamp workonSWH) 
{ 
	Calendar calendar = Calendar.getInstance();
	calendar.setTime(workonSWH);
	System.out.println(calendar.get(Calendar.DAY_OF_WEEK));
	Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
	System.out.println("Day of the week:" +day_of_wk);
	Integer week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);
	System.out.println("Week of the Month:" +week_of_mnt);
}

 private boolean isregionalEmp(String empID)
 {
	 boolean isregionalEmp=false;
	 String sql ="select count(*) from hr_employee where value ='"+empID+"'"
	 		//+ " and (ad_org_id in(1000110,1000256,1000267,1000304) or org_id in(1000110,1000256,1000267,1000304))"
			 // by ayesha from getAttendence report for alt saturday@19Nov2023@
	 		+ " and ("
	 		+ "		ad_org_id in(1000128, 1000152,1000382, 1000151,1000259,1000110,1000256,1000267,1000304,1000381,1000344,1000109,1000404,1000384,1000215) "
	 		+ " or (ad_org_id=1000266 AND org_id in(1000128, 1000152,1000382,1000151,1000259,1000110,1000256,1000267,1000304,1000381,1000344,1000109,1000404,1000384,1000215) )"
	 			+ ")"
	 		//end
	 		+ " ";
	 int emp=DB.getSQLValue(get_TrxName(), sql);
	 if(emp==1) isregionalEmp=true;
	 return isregionalEmp;
 }
		
 /*
  * by ayesha@27Nov2023@
  */

	private boolean IsRoster(int HR_Employee_ID, Timestamp startdate, Timestamp enddate) {
		
	boolean roster=false;
	String sql1="select distinct r.hr_employee_id from t_hr_roster r "
	 		+ " join hr_employee e on(r.hr_employee_id=e.hr_employee_id)"
			+ " where r.hr_employee_id ="+HR_Employee_ID
			+" and trunc(r.date1)::date between '"+startdate+"'::date and '"+enddate+"'::date "
					+ " and coalesce (t_hr_shift_id,0) > 0 ";
	 int Employee_ID=DB.getSQLValue(get_TrxName(), sql1);
	 if(Employee_ID>0) roster=true;
	 
	 return roster;
	}
	
	private boolean isWeekendRoster(int HR_Employee_ID, Timestamp fHS, String work_no) {
		
		boolean isweekend =false;
		String sql ="select count(*)::numeric weekend from t_hr_roster "
				+ " where hr_employee_id="+HR_Employee_ID+" " 
				+ " and trunc(date1) between '"+fHS+"' and '"+fHS+"' " 
				+ " and t_hr_shift_id in(select t_hr_shift_id from t_hr_shift where value='W')"
				+" and not exists ( select 1  "+ 
					    " from HR_HOSwSummery "+  
					    " where trunc(minentry) between '"+fHS+"' and '"+fHS+"'  "+
					    " and  work_no = '"+work_no+"'"+
					    " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'  "+
					    "  ) "
				+ " ";
		
		PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	if(rs.getInt(1) > 0) {
                	isweekend = true;
            	}
            }
        } // try
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
				
		return isweekend;
	}
	
	private BigDecimal leaveonWeekend(Timestamp startdate, Timestamp enddate, int HR_Employee_ID, String work_no, boolean roster, boolean isregionalEmp) {
		
		BigDecimal leaveDay = Env.ZERO;
		BigDecimal lfriDay = Env.ZERO;
		BigDecimal lSatDay = Env.ZERO;
		
		if(roster) {
			
			StringBuffer sql = new StringBuffer("");
			sql.append(" select  "
					+ "	sum(case when leavetaken = .5 then .5 else 1  "
					+ "			end ) leaveday "
					+ "from "
					+ "( "
					+ "	select "
					+ "		((generate_series(minentry, maxentry, '1 day'::interval))::date) as minentry, "
					+ "		a.late,a.work_no,a.hr_employee_id,remarks,leavetaken "
					+ "	from "
					+ "	(select "
					+ "		trunc(hh.servicedate) as minentry, "
					+ "		case when hh.leavetaken = .5 then "
					+ "			trunc(hh.servicedate+(hh.leavetaken) ) else trunc(hh.servicedate+(hh.leavetaken-1) ) "
					+ "			end as maxentry, "
					+ "		hh.LeaveType late ,hre.value work_no , "
					+ "		hre.hr_employee_id,hh.description remarks, hh.leavetaken "
					+ "	from "
					+ "		hr_history hh "
					+ "		join hr_employee as hre on (hh.hr_employee_ID = hre.hr_employee_ID) "
					+ "		join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id) "
					+ "		join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id) "
					+ "	where "
					+ "		hh.type ='V' and hh.processed='Y' "
					+ "		and (hh.LeaveType like '%LV%' or  hh.LeaveType like '%MAL%' or hh.LeaveType like '%OL%') "
					+ "		and hh.hr_employee_id = "+HR_Employee_ID+" "
					+ "		and ( (trunc(hh.servicedate)  between '"+startdate+"' and '"+enddate+"' ) "
					+ "		or (case when hh.leavetaken = .5 then "
					+ "			trunc(hh.servicedate+(hh.leavetaken) ) else trunc(hh.servicedate+(hh.leavetaken-1) ) "
					+ "			end)  between '"+startdate+"' and '"+enddate+"' ) "
					+ "	order by work_no, minentry "
					+ "	)as a "
					+ ") finalData"
					+ " where  trunc(minentry)  in  "
						+ " 	("
						+" select trunc(date1) from t_hr_roster "
						+ " where hr_employee_id="+HR_Employee_ID+" " 
						+ " and trunc(date1) between '"+startdate+"' and '"+enddate+"' "
						+ " and t_hr_shift_id in(select t_hr_shift_id from t_hr_shift where value='W')"
						+ "	) "
					   + ""+
					   " ");
			System.out.println("Query: " +sql);
			lfriDay = DB.getSQLValueBD(get_TrxName(), sql.toString());
			if(lfriDay==null) lfriDay=Env.ZERO;
			
			leaveDay =lfriDay;
			
		}else if(isregionalEmp) {
		//==============friday 
		/**
		 * Returns number of Friday leave.
		 */
		
		StringBuffer sql = new StringBuffer("");
		sql.append("select  "
				+ "	sum(case when leavetaken = .5 then .5 else 1  "
				+ "			end ) leaveday "
				+ "from "
				+ "( "
				+ "	select "
				+ "		((generate_series(minentry, maxentry, '1 day'::interval))::date) as minentry, "
				+ "		a.late,a.work_no,a.hr_employee_id,remarks,leavetaken "
				+ "	from "
				+ "	(select "
				+ "		trunc(hh.servicedate) as minentry, "
				+ "		case when hh.leavetaken = .5 then "
				+ "			trunc(hh.servicedate+(hh.leavetaken) ) else trunc(hh.servicedate+(hh.leavetaken-1) ) "
				+ "			end as maxentry, "
				+ "		hh.LeaveType late ,hre.value work_no , "
				+ "		hre.hr_employee_id,hh.description remarks, hh.leavetaken "
				+ "	from "
				+ "		hr_history hh "
				+ "		join hr_employee as hre on (hh.hr_employee_ID = hre.hr_employee_ID) "
				+ "		join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id) "
				+ "		join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id) "
				+ "	where "
				+ "		hh.type ='V' and hh.processed='Y' "
				+ "		and (hh.LeaveType like '%LV%' or  hh.LeaveType like '%MAL%' or hh.LeaveType like '%OL%') "
				+ "		and hh.hr_employee_id = "+HR_Employee_ID+" "
				+ "		and ( (trunc(hh.servicedate)  between '"+startdate+"' and '"+enddate+"' ) "
				+ "		or (case when hh.leavetaken = .5 then "
				+ "			trunc(hh.servicedate+(hh.leavetaken) ) else trunc(hh.servicedate+(hh.leavetaken-1) ) "
				+ "			end)  between '"+startdate+"'  and '"+enddate+"'  ) "
				+ "	order by work_no, minentry "
				+ "	)as a "
				+ ") finalData "
				+ "where  "
				+ "  to_char(minentry,'day') like '%friday%'"+
				   " ");
		System.out.println("Query: " +sql);
		lfriDay = DB.getSQLValueBD(get_TrxName(), sql.toString());
		if(lfriDay==null) lfriDay=Env.ZERO;
		
		//============= sat  leave
		sql= new StringBuffer("");
		sql.append("  "+
						"select coalesce(sum(leaveday),0)  "+
					    " from("
					    + " select  "
					    + "	sum(case when leavetaken = .5 then .5 else 1  "
					    + "			end ) leaveday, minentry  "
					    + "from "
					    + "( "
					    + "	select "
					    + "		((generate_series(minentry, maxentry, '1 day'::interval))::date) as minentry, "
					    + "		a.late,a.work_no,a.hr_employee_id,remarks,leavetaken "
					    + "	from "
					    + "	(select "
					    + "		trunc(hh.servicedate) as minentry, "
					    + "		case when hh.leavetaken = .5 then "
					    + "			trunc(hh.servicedate+(hh.leavetaken) ) else trunc(hh.servicedate+(hh.leavetaken-1) ) "
					    + "			end as maxentry, "
					    + "		hh.LeaveType late ,hre.value work_no , "
					    + "		hre.hr_employee_id,hh.description remarks, hh.leavetaken "
					    + "	from "
					    + "		hr_history hh "
					    + "		join hr_employee as hre on (hh.hr_employee_ID = hre.hr_employee_ID) "
					    + "		join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id) "
					    + "		join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id) "
					    + "	where "
					    + "		hh.type ='V' and hh.processed='Y' "
					    + "		and (hh.LeaveType like '%LV%' or  hh.LeaveType like '%MAL%' or hh.LeaveType like '%OL%') "
					    + "		and hh.hr_employee_id = "+HR_Employee_ID+" "
					    + "		and ( (trunc(hh.servicedate)  between '"+startdate+"' and '"+enddate+"' ) "
					    + "		or (case when hh.leavetaken = .5 then "
					    + "			trunc(hh.servicedate+(hh.leavetaken) ) else trunc(hh.servicedate+(hh.leavetaken-1) ) "
					    + "			end)  between '"+startdate+"' and '"+enddate+"' ) "
					    + "	order by work_no, minentry "
					    + "	)as a "
					    + ") finalData "
					    + "where  "
					    + "  to_char(minentry,'day') like '%saturday%'"
					    + " group by minentry "
					    + ")as t "+
					    " where minentry in(select dat "+
						    "from "+
							"(Select row_number() over(order by dat) as sl,dname as wend ,dat "+
							 "from  "+
							 "(select to_char(((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date), 'day') as dname, "+
							  "((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date) as dat "+
							  ")as a  "+
							  "where a.dname like '%saturday%' "+
							") as p where sl not in(1,3)"
							+ extq_forAltSat
							+ ") "+
					 " ");
		
		System.out.println("Emp Saturday Count: " +sql);
		lSatDay=DB.getSQLValueBD(get_TrxName(), sql.toString());
		if(lSatDay==null) lSatDay=Env.ZERO;
		
		 leaveDay = lfriDay.add(lSatDay);
		
		}else {
			/**
			 * Returns number of Friday leave.
			 */
			
			StringBuffer sql = new StringBuffer("");
			sql.append("select  "
					+ "	sum(case when leavetaken = .5 then .5 else 1  "
					+ "			end ) leaveday "
					+ "from "
					+ "( "
					+ "	select "
					+ "		((generate_series(minentry, maxentry, '1 day'::interval))::date) as minentry, "
					+ "		a.late,a.work_no,a.hr_employee_id,remarks,leavetaken "
					+ "	from "
					+ "	(select "
					+ "		trunc(hh.servicedate) as minentry, "
					+ "		case when hh.leavetaken = .5 then "
					+ "			trunc(hh.servicedate+(hh.leavetaken) ) else trunc(hh.servicedate+(hh.leavetaken-1) ) "
					+ "			end as maxentry, "
					+ "		hh.LeaveType late ,hre.value work_no , "
					+ "		hre.hr_employee_id,hh.description remarks, hh.leavetaken "
					+ "	from "
					+ "		hr_history hh "
					+ "		join hr_employee as hre on (hh.hr_employee_ID = hre.hr_employee_ID) "
					+ "		join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id) "
					+ "		join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id) "
					+ "	where "
					+ "		hh.type ='V' and hh.processed='Y' "
					+ "		and (hh.LeaveType like '%LV%' or  hh.LeaveType like '%MAL%' or hh.LeaveType like '%OL%') "
					+ "		and hh.hr_employee_id = "+HR_Employee_ID+" "
					+ "		and ( (trunc(hh.servicedate)  between '"+startdate+"' and '"+enddate+"' ) "
					+ "		or (case when hh.leavetaken = .5 then "
					+ "			trunc(hh.servicedate+(hh.leavetaken) ) else trunc(hh.servicedate+(hh.leavetaken-1) ) "
					+ "			end)  between '"+startdate+"'  and '"+enddate+"'  ) "
					+ "	order by work_no, minentry "
					+ "	)as a "
					+ ") finalData "
					+ "where  "
					+ "  to_char(minentry,'day') like '%friday%'"+
					   " ");
			System.out.println("Query: " +sql);
			lfriDay = DB.getSQLValueBD(get_TrxName(), sql.toString());
			if(lfriDay==null) lfriDay=Env.ZERO;
			
			 leaveDay =lfriDay;
		}
		
		return leaveDay;
	}
	
	private BigDecimal leaveOnFestivalHoliday(Timestamp startdate,Timestamp enddate,int HR_Employee_ID, int AD_Org_ID ) throws SQLException
	{
		
		BigDecimal leaveDay = Env.ZERO;
	 
		StringBuffer sql = new StringBuffer("");
		sql.append(" select  "
				+ "	sum(case when leavetaken = .5 then .5 else 1  "
				+ "			end ) leaveday "
				+ "from "
				+ "( "
				+ "	select "
				+ "		((generate_series(minentry, maxentry, '1 day'::interval))::date) as minentry, "
				+ "		a.late,a.work_no,a.hr_employee_id,remarks,leavetaken "
				+ "	from "
				+ "	(select "
				+ "		trunc(hh.servicedate) as minentry, "
				+ "		case when hh.leavetaken = .5 then "
				+ "			trunc(hh.servicedate+(hh.leavetaken) ) else trunc(hh.servicedate+(hh.leavetaken-1) ) "
				+ "			end as maxentry, "
				+ "		hh.LeaveType late ,hre.value work_no , "
				+ "		hre.hr_employee_id,hh.description remarks, hh.leavetaken "
				+ "	from "
				+ "		hr_history hh "
				+ "		join hr_employee as hre on (hh.hr_employee_ID = hre.hr_employee_ID) "
				+ "		join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id) "
				+ "		join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id) "
				+ "	where "
				+ "		hh.type ='V' and hh.processed='Y' "
				+ "		and (hh.LeaveType like '%LV%' or  hh.LeaveType like '%MAL%' or hh.LeaveType like '%OL%') "
				+ "		and hh.hr_employee_id = "+HR_Employee_ID+" "
				+ "		and ( (trunc(hh.servicedate)  between '"+startdate+"' and '"+enddate+"' ) "
				+ "		or (case when hh.leavetaken = .5 then "
				+ "			trunc(hh.servicedate+(hh.leavetaken) ) else trunc(hh.servicedate+(hh.leavetaken-1) ) "
				+ "			end)  between '"+startdate+"' and '"+enddate+"' ) "
				+ "	order by work_no, minentry "
				+ "	)as a "
				+ ") finalData"
				+ " where  trunc(minentry)  in  "
				+ " 	( select date1  "
				+ " 	from c_nonbusinessday "
				+ " 	where (trunc(date1) between '"+startdate+"' and '"+enddate+"' ) "
				+"  and ("+AD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"
				+ "	) "
				   + " "+
				   " ");
		System.out.println("Query: " +sql);
		leaveDay = DB.getSQLValueBD(get_TrxName(), sql.toString());
		if(leaveDay==null) leaveDay=Env.ZERO;		
		
		return leaveDay;
	 }

	//end
}
	