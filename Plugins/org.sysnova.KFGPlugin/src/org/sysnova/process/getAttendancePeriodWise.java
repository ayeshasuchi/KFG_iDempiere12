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
import java.util.logging.Level;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.X_HR_Attendance;
import org.eevolution.model.X_HR_HOSwSummery;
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
*/
public class getAttendancePeriodWise extends SvrProcess {

	//@Override
	String RecordType="S";
	static Connection conn=null;
	static PreparedStatement sql1;
	private Timestamp date1;
	private Timestamp date2;
	
	protected void prepare() {
			ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null);
			else if (name.equals("dd1"))
				date1 = (Timestamp)para[i].getParameter();
			else if (name.equals("dd2"))
				date2 = (Timestamp)para[i].getParameter();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		 
	    }
		
		// TODO Auto-generated method stub
		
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
		String sql="select distinct work_no from HR_HOSwSummery where trunc(minentry) between '"+date1+"' and '"+date2+"'  order by work_no"; ///and work_no='1219482'
		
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
		// TODO Auto-generated method stub
		int AttendanceID=0;
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt=null;
		PreparedStatement pstmt1=null;
		ResultSet rs=null;
		ResultSet rs1=null;
		ResultSet rs2=null;
		ResultSet rs3=null;
		ResultSet rs4=null;
		Integer HR_Period_ID = 0;
		Timestamp startdate = null;
		Timestamp enddate = null;
		Integer HR_Employee_ID = 0;
		Integer AD_Org_ID = 0;
		BigDecimal present = Env.ZERO;
		//BigDecimal a = new BigDecimal(1);
		boolean active = true;
		PreparedStatement sql1;
		int HR_Attendance_ID = 0;
		ResultSet rs5=null;
		ResultSet rs6=null;
		ResultSet rs8=null;
		ResultSet rs9=null;
		ResultSet rs10=null;
		ResultSet rs11=null;
		BigDecimal fday = Env.ZERO;
		BigDecimal sday = Env.ZERO;
		BigDecimal esday = Env.ZERO;
		ResultSet rs7=null;
		BigDecimal count = Env.ZERO;
		Date fdate;
		Date sdate;
		BigDecimal halfday = new BigDecimal(.5);
		BigDecimal plv = Env.ZERO;
		BigDecimal hday = Env.ZERO;
		BigDecimal hdayp = Env.ZERO;
		BigDecimal FHS = Env.ZERO;
		BigDecimal BLVCnt = Env.ZERO;
		BigDecimal lvOnFH = Env.ZERO;
		PreparedStatement pstmt2=null;
		int HR_Job_ID = 0;
		int HR_Department_ID = 0;
		Timestamp EStartDate = null;

		BigDecimal totPeriodDays=Env.ZERO;
		
		sql = new StringBuffer("");
		sql.append("Select HR_Employee_ID,AD_Org_ID,HR_Job_ID,HR_Department_ID,StartDate from hr_employee where value ='"+work_no+"'");
		System.out.println(sql);
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if(rs.next())
			{
				HR_Employee_ID = rs.getInt(1);
				AD_Org_ID = rs.getInt(2);
				HR_Job_ID = rs.getInt(3);
				HR_Department_ID = rs.getInt(4);
				EStartDate = rs.getTimestamp(5);
			}
			if(rs!=null) rs.close();
			if(pstmt!=null) pstmt.close();
		if(HR_Employee_ID > 0)
		{	
			sql = new StringBuffer("");
			
			java.sql.Date      date      = new           java.sql.Date(minentry.getTime()); 
			sql.append("SELECT hr_period_id,startdate,enddate from hr_period where '"+date+"' between startdate  and enddate ");

			//sql.append("SELECT hr_period_id,startdate,enddate from hr_period where cast('"+minentry+"' as date) between startdate  and enddate ");
			System.out.println(sql);
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs1 = pstmt.executeQuery();
				
			if(rs1.next())
			{
				HR_Period_ID = rs1.getInt(1);
				startdate = rs1.getTimestamp(2);
				enddate = rs1.getTimestamp(3);
			}
			if(rs1!=null) rs1.close();
			if(pstmt!=null) pstmt.close();
			
			if(HR_Period_ID > 0)
			{
			String sqld = ("SELECT HR_Attendance_ID FROM HR_Attendance WHERE HR_EMPLOYEE_ID = '"+HR_Employee_ID+"'"
						+ " AND HR_PERIOD_ID = '"+HR_Period_ID+"'"
						);
			System.out.println(sqld);
			pstmt = DB.prepareStatement(sqld.toString(), get_TrxName());
			rs2 = pstmt.executeQuery();
			if(rs2.next())
			{
				HR_Attendance_ID = rs2.getInt(1);
				System.out.println("HR_Attendance_ID " +HR_Attendance_ID);
				
			}
			if(pstmt!=null) pstmt.close();
			if(rs2!=null) rs2.close();

			if(HR_Period_ID>0)
			{
				totPeriodDays=getMonthDays(HR_Period_ID);	
			}
				
			/////////////////////////////////Attendance count//////////////////////
			sql = new StringBuffer("");
			
			sql.append(" select count(Distinct trunc(minentry)) from HR_HOSwSummery"+
					   " where   trunc(minentry) "+
					   " between '"+startdate+"'  and '"+enddate+"'"+
					   " and work_no = '"+work_no+"'"+
					   " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'");
				
			
			System.out.println(sql);
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs4 = pstmt.executeQuery();
				
			if(rs4.next())
			{
				present = rs4.getBigDecimal(1);
				System.out.println("present" +present);
			}
			if(rs4!=null) rs4.close();
			if(pstmt!=null) pstmt.close();
			
			/**
			 * added by shyamal on 18-08-14: when card punch is after 12 then point will .5 day late 
			 * and .5 day leave is not entered in the system
			 * then present=.5 and unAuthabsent=.5
			 * when .5 day leave entry will entered entry will update automatically
			 * then .5 will present and .5 will available in leave.
			 */
			String sqlHDLP=" select coalesce(sum(point),0) from HR_HOSwSummery"+
			   " where   trunc(minentry) "+
			   " between '"+startdate+"'  and '"+enddate+"'"+
			   " and work_no = '"+work_no+"'"+
			   " and point=0.5";
			BigDecimal HDLP=DB.getSQLValueBD(get_TrxName(), sqlHDLP);
			present=present.subtract(HDLP);
			
			//end added by shyamal on 18-08-14:
			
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
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs5 = pstmt.executeQuery();

			if(rs5.next())
			{
				fday = rs5.getBigDecimal(1);
			}
			if(rs5 != null)
				rs5.close();
			if(pstmt!=null) pstmt.close();
			
			/**
			 * Returns number of Friday  worked and deduct from total number of Friday and increase total present days.
			 */
			
			sql = new StringBuffer("");
			sql.append(" select hr_employee_id,sum(h) as fridaylieu"+
					   " from ( select 1 as a,hr_employee_id,case when cast(late as int) >= 6 then 1 else .5 end as h"+
					   " from ( select late as late,hr_employee_id,to_char(minentry,'day'),minentry"+
					   " from  hr_hoswsummery as hrs"+
					   " left join hr_employee as hre on (hrs.work_no = hre.value)"+
					   " join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"+
					   " join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"+
					   " where (hre.hr_employee_id = '"+HR_Employee_ID+"') and"+
					   " (trunc(minentry) between '"+startdate+"'  and '"+enddate+"')"+
					   " and late != 'Yes' and late != 'No'and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%' and late not like '%Tour%'"+
					   " and to_char(minentry,'day') like '%friday%')as f)as f1"+
					   " group by hr_employee_id"+
					   " order by hr_employee_id");
			System.out.println("Query: " +sql);
			pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
			rs8 = pstmt1.executeQuery();
			if(rs8.next())
			{
				count = rs8.getBigDecimal(2);
				System.out.println("Friday lieu" +count);
				
			}
			if(rs8 != null) rs8.close();
			if(pstmt1!=null) pstmt1.close();
			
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
			
			/**
			 * Returns number of half day worked when another half day is leave of a full working day 
			 * add by shyamal : escape 2 lv on same date. i.e not consider .5 leave and .5 leave on same date
			 */
			
			sql = new StringBuffer("");
			sql.append("  select sum(COALESCE(plv,0)) as plv,hr_employee_id"+ 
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
					   " group by hr_employee_id");
			System.out.println("Query: " +sql);
			pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
			rs9 = pstmt1.executeQuery();
			if(rs9.next())
			{
				plv = rs9.getBigDecimal(1);
				System.out.println();
				
			}
			if(rs9 != null) rs9.close();
			if(pstmt1!=null) pstmt1.close();
			
			if(plv != null && plv.compareTo(Env.ZERO) == 1)
				present = present.subtract(plv);
			
			
			////////////////////////////end//////////////////////////////////////
	
			/**
			 * Returns number of Saturday  of a period 
			 */
			
			sql = new StringBuffer("");
			sql.append("(Select count(dname) as wend"+
						" from "+
						" (select to_char(((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date), 'day') as dname"+
						" )as a"+
						" where a.dname like '%saturday%')"
					);
			
			System.out.println("Saturday Count: " +sql);
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs6 = pstmt.executeQuery();
			
			if(rs6.next())
			{
				sday = rs6.getBigDecimal(1);
				System.out.println("Saturday " +fday);
				
			}
			if(rs6 != null)
				rs6.close();
			if(pstmt!=null) pstmt.close();
			
			/**
			 * Returns number of Saturday Worked of a period. 
			 */
			
			sql = new StringBuffer("");
			sql.append("select count(day)"+
					   " from( select to_char(minentry, 'day') as day" +
					   " from HR_HOSwSummery "+
					   " where trunc(minentry) between '"+startdate+"' and '"+enddate+"' "+
					   " and  work_no = '"+work_no+"'"+
					   " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'"+
					   " and to_char(minentry, 'day') like '%saturday%')as t"
					   );
			System.out.println("Emp Saturday Count: " +sql);
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs7 = pstmt.executeQuery();
			if(rs7.next())
			{
				esday = rs7.getBigDecimal(1);
			}
			if(rs7 != null)
				rs7.close();
			if(pstmt!=null) pstmt.close();
			
			///////////////////
			
			/**
			 * This query returns number of festival holidays on Saturday.
			 */
			//added on 08-07-14 by shyamal
			FHS= HolidayOnSaturday(startdate,enddate,HR_Employee_ID,sday,esday);
			BLVCnt=bridgeLeave(startdate, enddate, HR_Employee_ID);
			lvOnFH=leaveOnFestivalHoliday(startdate, enddate, HR_Employee_ID);
			 //end added on 08-07-14	
			/**
			 * This query returns number of festival holidays within the period except Friday.
			 */
			
			sql = new StringBuffer("");
			sql.append(" select count(day) as hday from"+
					   " (select 1 as a,name as hday,date1,to_char(date1, 'day') as day"+
					   " from c_nonbusinessday"+
					   " where (trunc(date1) between '"+startdate+"'  and '"+enddate+"')"+
					   " )as h "+ //where h.day not like '%friday%'"+
					   " group by h.a");
			
			System.out.println("hday Count: " +sql);
			pstmt2 = DB.prepareStatement(sql.toString(), get_TrxName());
			rs10 = pstmt2.executeQuery();
			if(rs10.next())
			{
				hday = rs10.getBigDecimal(1);
			}
			if(rs10 != null)
				rs10.close();
			if(pstmt2!=null) pstmt2.close();
		
			if(hday!= Env.ZERO)
			{
			
				/**
				 * It will return number of days work on Festival holiday
				 * These days will deduct from festival holiday and number of present days will increase and save in hr_attendance.  
				 */

				sql = new StringBuffer("");
				sql.append(" select hr_employee_id,sum(h) as hdaylieu"+
						" from ( select 1 as a,hr_employee_id,case when cast(late as int) >= 6 then 1 else .5 end as h"+
						" from ( select late as late,hr_employee_id,to_char(minentry,'day'),minentry"+
						" from  hr_hoswsummery as hrs"+
						" left join hr_employee as hre on (hrs.work_no = hre.value)"+
						" join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"+
						" join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"+
						" where (hre.hr_employee_id = '"+HR_Employee_ID+"') and"+
						" (trunc(minentry) between '"+startdate+"'  and '"+enddate+"')"+
						" and late != 'Yes' and late != 'No' and late not like '%LV%' and  late not like '%MAL%' and late not like '%Tour%' and late not like '%OL%'"+
						" and to_char(minentry,'day') not like '%friday%')as f)as f1"+
						" group by hr_employee_id"+
						" order by hr_employee_id");
				System.out.println("Query: " +sql);
				pstmt2 = DB.prepareStatement(sql.toString(), get_TrxName());
				rs11 = pstmt2.executeQuery();
				if(rs11.next())
				{
					hdayp = rs11.getBigDecimal(2);
				}
				if(rs11 != null)
					rs11.close();
				if(pstmt2!=null) pstmt2.close();
	
				////////////////////////end/////////////////////////////////////
			}
			/////////////////////////////////////////////////////////////
			
			if (AD_Org_ID != 1000125) //without toon bangla
			{
				sday = sday.divide(new BigDecimal(2));
				esday = esday.divide(new BigDecimal(2));
				present = present.subtract(esday);
				
				//WeeklyHoliday = 
			}
			
			
			//setUnauthorizedAbsent added by shyamal
			
			if(HR_Attendance_ID > 0)
			{
				X_HR_Attendance HRAttendance = new X_HR_Attendance(getCtx(),HR_Attendance_ID,get_TrxName());
				AttendanceID=HRAttendance.getHR_Attendance_ID();
				System.out.println("object created");
				if (!HRAttendance.isProcessed()) //priyanka,May 8
				{
				HRAttendance.setPresent(present);
				HRAttendance.setWeeklyHoliday((fday.add(sday)).subtract(FHS).subtract(BLVCnt));
				HRAttendance.setFestivalHoliday((hday.subtract(hdayp)).subtract(lvOnFH));
				HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				
				BigDecimal totaldays=present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH)).add(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave()).add(HRAttendance.getMaternityLeave()).add(HRAttendance.getMedicalLeave()).add(HRAttendance.getOtherLeave1()).add(HRAttendance.getOtherLeave2()));	
				Boolean is_Save=HRAttendance.save();
				}
				
			}
			else
			{
				System.out.println("----------Attendance Processing----------");
				X_HR_Attendance HRAttendance = new X_HR_Attendance(getCtx(),0,get_TrxName());
				
				HRAttendance.setAD_Org_ID(AD_Org_ID);
				HRAttendance.setIsActive(active);
				HRAttendance.setValue(work_no);
				//HRAttendance.setHR_Department_ID(HR_Department_ID); //May20
				//HRAttendance.setHR_Job_ID(HR_Job_ID);
				//HRAttendance.setstartdate(EStartDate);
				HRAttendance.setHR_Period_ID(HR_Period_ID);
				HRAttendance.setHR_Employee_ID(HR_Employee_ID);;
				HRAttendance.setProcessing(false);
				HRAttendance.setPresent(present);
				HRAttendance.setWeeklyHoliday((fday.add(sday)).subtract(FHS).subtract(BLVCnt));
				HRAttendance.setFestivalHoliday((hday.subtract(hdayp)).subtract(lvOnFH));
				HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				
				BigDecimal totaldays=present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH)).add(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave()).add(HRAttendance.getMaternityLeave()).add(HRAttendance.getMedicalLeave()).add(HRAttendance.getOtherLeave1()).add(HRAttendance.getOtherLeave2()));	
				Boolean is_Save=HRAttendance.save();
				AttendanceID=HRAttendance.getHR_Attendance_ID();
			}
			}
			else
			{
				System.out.println("No Period is mentioned");
			}
				
		}	
			
			
		}catch (SQLException e) {
			
			e.printStackTrace();

		}
		finally
		{
			//DB.close(pstmt);
			if (pstmt != null)
				pstmt.close();
			if (rs1 != null)
				rs1.close();
			if (rs2 != null)
				rs2.close();
			if (rs3 != null)
				rs3.close();
			if (rs4 != null)
				rs4.close();
			
//			if(get_TrxName() != null)
//				get_TrxName().com
			
		
			//get_TrxName()
			
		}

/**
 * 
 * Code added by shyamal 0n 04-06-14: keep upToDate   hr_hoswsummery and hr_attendance table with leave entry
 * Retrieve all leave entry from hr_history and update hr_attendance table with the leave entry.
 * Delete leave entry from hr_hoswsummery and insert to hr_hoswsummery table.		
 */
	BigDecimal tCLV=Env.ZERO,tALV=Env.ZERO,tMAL=Env.ZERO,tMLV=Env.ZERO,tOLP=Env.ZERO,tOLU=Env.ZERO;	
	if(HR_Period_ID>0){
		
	String sqlLV="select value,servicedate minentry,(((servicedate+leavetaken)-(case when leavetaken<1 then 0 else 1 end))::timestamp) maxentry,leavetype late,leavetaken,description remark,AD_Org_ID from hr_history where hr_employee_id="+HR_Employee_ID+" and servicedate between '"+startdate+"'  and '"+enddate+"' and type='V' and processed='Y' and leavetype not in('ALL','CLL','ULL') order by servicedate"; 

	PreparedStatement pstmtLV=null;
	pstmtLV = DB.prepareStatement(sqlLV, get_TrxName());
	ResultSet rsLV=pstmtLV.executeQuery();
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
			X_HR_Attendance HRAttendance = new X_HR_Attendance(getCtx(),AttendanceID,get_TrxName());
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
				HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				
				BigDecimal totaldays=present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH)).add(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave()).add(HRAttendance.getMaternityLeave()).add(HRAttendance.getMedicalLeave()).add(HRAttendance.getOtherLeave1()).add(HRAttendance.getOtherLeave2()));	
				Boolean is_Save=HRAttendance.save();
				AttendanceID=HRAttendance.getHR_Attendance_ID();
			}
		}
		if(tempDate==null || (tempDate.compareTo(minDate)!=0)){
		PreparedStatement sqld=DB.prepareStatement("delete from HR_HOSwSummery where minentry='"+minDate+"' and work_no='"+work_no+"' and dept is null and (late like '%LV%' or late like '%MAL%' or late like '%OL%')",get_TrxName());
		d=sqld.executeUpdate();
		sqld.close();
		tempDate=minDate;
		}
	
		/*
		PreparedStatement sqlInsert = DB.prepareStatement("insert into HR_HOSwSummery
		(work_no,minentry,maxentry,late,remarks) values
		('"+value+"','"+minDate+"','"+maxDate+"','"+leavetype+"','"+remark+"')", get_TrxName());
		int in=sqlInsert.executeUpdate();
		sqlInsert.close();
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
	if(rsLV!=null) rsLV.close();
	if(pstmtLV!=null) pstmtLV.close();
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
	 
//Method added by shyamal on 08-07-14: 	 
private BigDecimal HolidayOnSaturday(Timestamp startdate,Timestamp enddate,int HR_Employee_ID,BigDecimal sday,BigDecimal esday)
{
	/**
	 * This query returns number of festival holidays on Saturday.
	 */
	//added on 08-07-14
	String LvOnSatSql="select count(leavetaken) as hday from hr_history where (trunc(servicedate) between '"+startdate+"'  and '"+enddate+"' and to_char(servicedate,'day') like '%saturday%' and leavetype not in('ALL','CLL','ULL') and HR_Employee_ID="+HR_Employee_ID+")";
	BigDecimal LvOnSat=Env.ZERO;
	int LvOnSat1=DB.getSQLValue(get_TrxName(), LvOnSatSql);
	if(LvOnSat1<0) LvOnSat=Env.ZERO;
	else LvOnSat=new BigDecimal(LvOnSat1);
	
String sql = " select count(day) as hday from"+
			   " (select 1 as a,name as hday,date1,to_char(date1, 'day') as day"+
			   " from c_nonbusinessday"+
			   " where (trunc(date1) between '"+startdate+"'  and '"+enddate+"')"+
			   " )as h where h.day like '%saturday%'"+
			   " group by h.a";
	
	BigDecimal FHS2=Env.ZERO;
	int FHS1=DB.getSQLValue(get_TrxName(), sql);
	if(FHS1<0) FHS2=Env.ZERO;
	else FHS2=new BigDecimal(FHS1);
	
		if(FHS2.compareTo(Env.ZERO)==1)
		{
			/*BigDecimal notWorked=(sday.subtract(LvOnSat)).subtract(esday);
			if(sday.compareTo(esday)==0) FHS2=new BigDecimal(0);
			else if(FHS2.compareTo(notWorked)==0 || FHS2.compareTo(notWorked)==1)
			{
				FHS2=(notWorked).divide(new BigDecimal(2));
			}
			else
			{*/
				FHS2=(FHS2).divide(new BigDecimal(2));
		///	}
		}
			
	///	Festival holiday on friday	
			
			String sqlFHF = " select count(day) as hday from"+
			   " (select 1 as a,name as hday,date1,to_char(date1, 'day') as day"+
			   " from c_nonbusinessday"+
			   " where (trunc(date1) between '"+startdate+"'  and '"+enddate+"')"+
			   " )as h where h.day like '%friday%'"+
			   " group by h.a";	
			
			int FHF=DB.getSQLValue(get_TrxName(), sqlFHF);
			if(FHF>0) FHS2=FHS2.add(new BigDecimal(FHF));
		///}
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
	pstmtBLV = DB.prepareStatement(BLVSql, get_TrxName());
	rsBLV = pstmtBLV.executeQuery();
	
	while(rsBLV.next())
	{
		Timestamp  d1= rsBLV.getTimestamp(1);
		Timestamp  d2= rsBLV.getTimestamp(2);
		
		String FriSatSql="select count(day) from(select to_char(((generate_series('"+d1+"', '"+d2+"', '1 day'::interval))::date), 'day') as day) as p where day like '%friday%' or day like '%saturday%'";
		int dayCKCnt1=DB.getSQLValue(get_TrxName(), FriSatSql);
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
		
		int FHSAndBL=DB.getSQLValue(get_TrxName(), sql);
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
private BigDecimal leaveOnFestivalHoliday(Timestamp startdate,Timestamp enddate,int HR_Employee_ID) throws SQLException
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
	pstmtBLV = DB.prepareStatement(BLVSql, get_TrxName());
	rsBLV = pstmtBLV.executeQuery();
	
	while(rsBLV.next())
	{
		Timestamp  d1= rsBLV.getTimestamp(1);
		Timestamp  d2= rsBLV.getTimestamp(2);
		
		String SqLvAndFH="select count(date1) as num from (select date1,to_char(date1, 'day') as day  from c_nonbusinessday where date1 between '"+d1+"'  and '"+d2+"' and to_char(date1, 'day') not like '%saturday%') as p";
		LvAndFHCnt1=DB.getSQLValueBD(get_TrxName(), SqLvAndFH);
		LVAndFHCnt=LVAndFHCnt.add(LvAndFHCnt1);
		
		String SqlLvAndFHOnSaturday="select count(date1) as num from (select date1,to_char(date1, 'day') as day  from c_nonbusinessday where date1 between '"+d1+"'  and '"+d2+"' and to_char(date1, 'day') like '%saturday%') as p";
		LvAndFHOnSaturdayCnt1=DB.getSQLValueBD(get_TrxName(), SqlLvAndFHOnSaturday);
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
		
}
	
