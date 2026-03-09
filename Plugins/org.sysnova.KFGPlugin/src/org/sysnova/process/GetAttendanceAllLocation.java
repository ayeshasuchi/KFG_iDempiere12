package org.eevolution.process;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.StringTokenizer;
import java.util.logging.Level;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.X_HR_Attendance;
import org.eevolution.model.X_HR_Employee;
import org.eevolution.model.X_HR_HOSwSummery;


/**
 * GetAttendance(2nd process)
 * 
 * ,'0810779','0810782','1118706'and work_no in('0610797')
 * @author Priyanka@Sysnova.com
 * updated by shyamal@sysnova.com on 04-06-14
 * updated by shyamal@sysnova.com on 25-06-14 with late leave and half day tour
 * 
 * Issue covered:
 * 1> If employee workingDay+holiday is less than period days then remaining days will set to UnAuthorisedAbsent
 * 2> If employee works on festivalHolidays or weekend then number of workedDays will set to present days and deduct from festivalHoliday or weekend.
 * 3> works half day and take other half day as leave
 *  * @21oct2024 org wise holiday changes@by ayesha @  c_nonbusinessday ,regexp_split_to_table
*/

public class GetAttendanceAllLocation extends SvrProcess {
	String RecordType="S";
	private static Connection con=null;
	static Connection conn=null;
///	private static ResultSet rset=null;
///	static PreparedStatement sql1;
	
	private BigDecimal m_AD_Org_ID=Env.ZERO;
	private java.util.Date dateFrom;
	private java.util.Date dateTo;

	int HR_Employee_ID =0;

	protected void prepare() 
	{
	
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null);
			else if (name.equals("dd1"))
				dateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("dd2"))
				dateTo = (Timestamp)para[i].getParameter();
			else if (name.equals("AD_Org_ID"))
				m_AD_Org_ID = (BigDecimal)para[i].getParameter();
			else if (name.equals("HR_Employee_ID"))
				HR_Employee_ID = (Integer)para[i].getParameterAsInt();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		 
	    }
	}

	String emplist="";
	String org_Node_ID="";
	int node_no=0;
	int login_user_ID=Env.getAD_User_ID(Env.getCtx());
	@Override
	protected String doIt() throws Exception {

	PreparedStatement pstmtNode=null;
	ResultSet rsetNode=null;
	PreparedStatement pstmtEmp=null;
	ResultSet rsetEmp=null;
		
	try {
		String sqlNodeno="select nodeno,ad_org_id from T_AttendanceAllLocationNode where isactive='Y' and type='OL'";
		if(m_AD_Org_ID.compareTo(Env.ZERO)==1)
		{
			sqlNodeno=sqlNodeno+" and ad_org_id="+m_AD_Org_ID+" ";
		}

		pstmtNode = DB.prepareStatement(sqlNodeno.toString(), get_TrxName());
		rsetNode = pstmtNode.executeQuery();
			
			while(rsetNode.next())
			{
				node_no= rsetNode.getInt(1);
				CheckDataCard(node_no);
			}
			GetDataCard();
			
	}catch (Exception e) {
		e.printStackTrace();
	}
	finally
	{
		DB.close(rsetNode,pstmtNode);
		rsetNode=null;pstmtNode=null;
	}

	DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
	java.util.Date currentDate = new java.util.Date();
	String msg ="completed on: "+dateFormat.format(currentDate);
 	return msg;
	}

	@SuppressWarnings("deprecation")
	///private void GetDataCard(String empCode) throws Exception, ParseException {
	private void GetDataCard() throws Exception, ParseException {
		
		String sql;
		PreparedStatement stmt=null;
		PreparedStatement stmt1=null;
		ResultSet rs4=null;
		PreparedStatement stmt2=null;
		
		
		PreparedStatement pstmt=null;
		ResultSet rs=null;
		
		PreparedStatement pstmt2=null;
		ResultSet rset4=null;
		
		PreparedStatement stmtsql1=null;
		ResultSet rset1=null;;
		
		PreparedStatement stmtsql3 = null;
		
		PreparedStatement stmtcurgen = null;;;
		ResultSet rset=null;
		
		///boolean isregionalEmp=isregionalEmp(empCode);
		
		int count = 0;
		String time11 = null;
		StringBuffer nsql = new StringBuffer("");
		
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				String datemFrom = sdf.format(dateFrom);
				String datemTo = sdf.format(dateTo);
				String date3From = datemFrom.concat(" 00:00:00");
				String date4To = datemTo.concat(" 23:59:59");
				String sqld="delete from HR_HOSwSummery where trunc(minentry::date) between '"+date3From+"' and '"+date4To+"'  and dept='ALOC' and card_no='S'";// and work_no='"+empCode+"'";
				if(m_AD_Org_ID.compareTo(Env.ZERO)==1)
				{
					sqld="DELETE from HR_HOSwSummery WHERE HR_HOSwSummery_id in " + 
							"( " + 
							"SELECT HR_HOSwSummery_id  FROM HR_HOSwSummery " + 
							"join hr_employee e on(e.value=work_no) where trunc(minentry::date) between '"+date3From+"' and '"+date4To+"'  and dept='ALOC' and card_no='S' and (e.ad_org_id="+m_AD_Org_ID+" or e.org_id="+m_AD_Org_ID+")" + 
							")";// and work_no='"+empCode+"'";
				}
				if( HR_Employee_ID >  0)
				{
					sqld="DELETE from HR_HOSwSummery WHERE HR_HOSwSummery_id in " + 
							"( " + 
							"SELECT HR_HOSwSummery_id  FROM HR_HOSwSummery " + 
							"join hr_employee e on(e.value=work_no) where trunc(minentry::date) between '"+date3From+"' and '"+date4To+"'  and dept='ALOC' and card_no='S' and e.HR_Employee_ID="+HR_Employee_ID+
							")";// and work_no='"+empCode+"'";
				}
				
				stmt=DB.prepareStatement(sqld);
				stmt.executeUpdate();
				DB.close(stmt);
				stmt=null;
			
			sql=("SELECT distinct dtdate ,work_no " + 
					"from ( "+ 
					"SELECT trunc(dt_date)::date AS dtdate ,work_no " + 
					"FROM HR_HOSwape where dt_date between '"+date3From+"' and '"+date4To+"' " + 
					"and dept like '%ALOC%' order by work_no, dt_date::date "+ 
					") as p order by work_no, dtdate");
			
			if(m_AD_Org_ID.compareTo(Env.ZERO)==1)
			{
				sql=("SELECT distinct dtdate ,work_no " + 
						"from ( "+ 
						"SELECT trunc(dt_date)::date AS dtdate ,work_no " + 
						"FROM HR_HOSwape join hr_employee e on(e.value=work_no) where dt_date between '"+date3From+"' and '"+date4To+"' " + 
						"and dept like '%ALOC%' and (e.ad_org_id="+m_AD_Org_ID+" or e.org_id="+m_AD_Org_ID+")  order by work_no, dt_date::date "+ 
						") as p order by work_no, dtdate");
			}
			
			if( HR_Employee_ID > 0 )
			{
				sql=("SELECT distinct dtdate ,work_no " + 
						"from ( "+ 
						"SELECT trunc(dt_date)::date AS dtdate ,work_no " + 
						"FROM HR_HOSwape join hr_employee e on(e.value=work_no) where dt_date between '"+date3From+"' and '"+date4To+"' " + 
						"and dept like '%ALOC%' and e.HR_Employee_ID="+HR_Employee_ID+ " order by work_no, dt_date::date "+ 
						") as p order by work_no, dtdate");
			}
			
			try {	
			stmtcurgen = DB.prepareStatement(sql, get_TrxName());
			rset = stmtcurgen.executeQuery();
			while(rset.next())
			{
                String Des = "No";
				System.out.println(rset.getDate(1));
				System.out.println(rset.getString(2));
			
			// add by shyamal 
				String datestr = rset.getString(1);
				SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
		    	Calendar c = Calendar.getInstance();
		    	c.setTime(df.parse(datestr));
		    	Timestamp dateTstmp = new Timestamp(c.getTimeInMillis());
		    	Date datee= new Date(dateTstmp.getTime());
			// end shyamal
		    	String work_no1 = rset.getString(2);
		    	if(work_no1.contentEquals("1930245"))
		    	{
		    		System.out.println("Test");
		    	}
			///	java.util.Date datee = rset.getDate(1);
				SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
                String date = sdf1.format(datee);
				String id = rset.getString(2);
				String date1 = date.concat(" 01:01:01");
				String date2 = date.concat(" 23:59:59");
				System.out.println(date1);
				System.out.println(date2);
				
				if(work_no1 == null)
					continue;
				/////roster duty///
				int sftTime=0;
			    int sftLateTime1=0;
			    int sftLateTime2=0;
			    int sftLateTime3=0;
				
				boolean rosterexist=rosterExist(work_no1, date);
				if(rosterexist)
				{
					rosterDetails(work_no1, date);
					
					if(shiftStartTime==null) continue;
					
					String startDate = date.concat(" "+shiftStartTime);
					String endDate  = date.concat(" "+shiftEnfTime);
					SimpleDateFormat shiftdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					
					java.util.Date startDate1 = shiftdf.parse(startDate);
					java.util.Date endDate1 = shiftdf.parse(endDate);
					
				    Timestamp shiftStartDate = Timestamp.valueOf(shiftdf.format(startDate1));
				    Timestamp shiftEndDate = Timestamp.valueOf(shiftdf.format(endDate1));
				    				        
				    long l1=shiftStartDate.getTime()-(3600000); // 1 hour  3600000 ms (in time)
				    long l2=shiftStartDate.getTime()+(46800000); // 13 hours 46800000 ms // 11 hour  39600000 ms (out time) @24oct2024@ayesha@
				    
				    Timestamp shiftStartDate1 = new Timestamp(l1);
				    Timestamp shiftEndDate1 = new Timestamp(l2);
				    
				    date1 = shiftdf.format(shiftStartDate1);
				    date2 = shiftdf.format(shiftEndDate1);
				    				    
				    SimpleDateFormat sftTF = new SimpleDateFormat("HHmmss");
				    String sftStartTime=sftTF.format(shiftStartDate);
				    
				    sftTime=Integer.parseInt(sftStartTime);
				    sftLateTime1=sftTime+Integer.parseInt("010059");
				    sftLateTime2=sftTime+Integer.parseInt("020059");
				    sftLateTime3=sftTime+Integer.parseInt("030059");
				}
				
				//end//
				nsql = new StringBuffer("");
				
				nsql.append("select min(dt_date),max(dt_date),dc.work_no " +
							" from HR_HOSwape dc " +
							" where dc.dt_date between '"+date1+"' " +
							" and '"+date2+"'" +
							" and dc.work_no= '"+work_no1+"' " +
						    " group by dc.work_no");
				System.out.println(nsql);
			try {
				pstmt = DB.prepareStatement(nsql.toString(), get_TrxName());
				rs=pstmt.executeQuery();
				while(rs.next())
				{
					System.out.println(rs.getString(1));
					System.out.println(rs.getString(2));
					System.out.println(rs.getString(3));
					String card_no = rs.getString(1);
					java.sql.Timestamp minentry = rs.getTimestamp(1);
					java.util.Date minen = rs.getDate(1);
					java.sql.Timestamp maxentry = rs.getTimestamp(2);
					String work_no = rs.getString(3);
					String name = getDayName(minentry,Locale.US);
					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HHmmss");
					String dt2 = formatter.format(minentry);
					BigDecimal point = Env.ZERO;
					
					
					Calendar calendar = Calendar.getInstance();
					calendar.setTime(minentry);
			        System.out.println(calendar.get(Calendar.DAY_OF_WEEK));
					Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
					System.out.println("day ok wk" +day_of_wk);
					Integer week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);
					System.out.println("day ok wk" +week_of_mnt);
					
					
					StringTokenizer strt = new StringTokenizer(dt2, " ") ;
					while(strt.hasMoreTokens())
					{
						String date11 = strt.nextToken();
						time11 = strt.nextToken();
					
					}
					System.out.println(name);
					System.out.println(dt2);
					
					
					///////////////////////For 1st & 2nd half Leave////////////////////////
					String  sqld1 =  "select description from hr_history where cast(servicedate as date) = '"+datee+"' and leavetaken = .5 and processed = 'Y' and description is not null"+
							 " AND (LeaveType like '%LV%' or LeaveType like '%MAL%' or LeaveType like '%OL%' ) and hr_employee_id=(select hr_employee_id from hr_employee where value='"+work_no1+"')";
					stmt1 = DB.prepareStatement(sqld1);
					try {
						rs4 = stmt1.executeQuery();
						while(rs4.next())
						{
							String description = rs4.getString(1);
							if (description!= null)
							{
								if (description.startsWith("1"))
								{
									day_of_wk = 7;
								}
								if (description.startsWith("2"))
								{
									day_of_wk = 1;
								}						
							}					
						}
					} catch (SQLException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
					finally
					{
						DB.close(rs4, stmt1);
						rs4=null;stmt1 = null;
					}
					///shyamal 25-06-14: if .5 day tour exist then swipe is late or not.
					String sqlTourPresent="Select count(late),minentry::time from HR_HOSwSummery where work_no= '"+work_no+"'  and trunc(minentry) = '"+minen+"' and late like '%Tour%' group by minentry";	
					   int tour=0;
					   String newString=null;
					   Integer TourTime=0;
					   PreparedStatement pstmtTorP=null;
					   ResultSet rsTotP=null;
					  /// pstmtTorP = DB.prepareStatement(sqlTourPresent.toString(), null);
					   pstmtTorP = DB.prepareStatement(sqlTourPresent.toString(), get_TrxName());
					   rsTotP=pstmtTorP.executeQuery();
						while(rsTotP.next())
						{
							tour=rsTotP.getInt(1);
							java.sql.Time minentryTotP = rsTotP.getTime(2);
							
							SimpleDateFormat TooPmatter = new SimpleDateFormat("HHmmss");
							String TorPdt2 = TooPmatter.format(minentryTotP);
							newString = ("HHmmss").format((String)TorPdt2);
							TourTime = Integer.parseInt(newString);
						}
						if(pstmtTorP!=null) pstmtTorP.close();
						if(rsTotP!=null) rsTotP.close();
					 ///end  		
					
					boolean isregionalEmp=isregionalEmp(work_no);
					Integer j = Integer.parseInt(time11);
					///roster duty//
					if(rosterexist)
					{
						if((j > sftTime))
						{
							Des = "Yes";
							
							if(sftTime <= j && j <= sftLateTime1)
							{
								point = new BigDecimal(1);
							}
							else if(sftLateTime1<= j && j<= sftLateTime2)
							{
								point = new BigDecimal(2);
								
							}
							else if(sftLateTime2<= j && j<= sftLateTime3)
							{
								point = new BigDecimal(3);
							}
							else
							{
								point = new BigDecimal(.5);
							}
						}
						else
						{
							Des = "No";  
						}
					}/// end
					else
					{
						if(day_of_wk!= 6)
						{
							if(isregionalEmp)
							{
								if(((day_of_wk== 7 && week_of_mnt==1) || (day_of_wk== 7 && week_of_mnt==3)) || (day_of_wk==1 || day_of_wk==2 || day_of_wk==3 || day_of_wk==4 || day_of_wk==5))
								{

									String time1 = "090100";
									Integer i = Integer.parseInt(time1);
									//shyamal : if tour exist for 2nd half then late consider after 9 am
									if(tour>0 && j<TourTime)
									{
										if (j > i)
										{
											Des = "Yes";
											
											if(i <= j && j <= Integer.parseInt("100059"))
											{
												point = new BigDecimal(1);
											}
											else if(Integer.parseInt("100100")<= j && j<= Integer.parseInt("110059"))
											{
												point = new BigDecimal(2);
											}
											else if(Integer.parseInt("110100")<= j && j<= Integer.parseInt("120059"))
											{
												point = new BigDecimal(3);
											}
											else
											{
												point = new BigDecimal(.5);
											}
										}
										else
										{
											Des = "No";  
										}
									}
									//shyamal : if tour exist for 1st half then late consider after 1.30 pm
									
									else if(tour>0 && j>TourTime)
									{
										String time2 = "133100";
										Integer k = Integer.parseInt(time2);
										
										if(j>k)
										{
											Des = "Yes";
											if(k <= j && j <= Integer.parseInt("143059") )
											{
												point = new BigDecimal(1);
											}
											else if(Integer.parseInt("143100") <= j)
											{
												point = new BigDecimal(2);
											}
										}
										else
										{
											Des = "No";
										}
									}
									//end
									else
									{
										if (j > i)
										{
											Des = "Yes";
											
											if(i <= j && j <= Integer.parseInt("100059"))
											{
												point = new BigDecimal(1);
											}
											else if(Integer.parseInt("100100")<= j && j<= Integer.parseInt("110059"))
											{
												point = new BigDecimal(2);
												
											}
											else if(Integer.parseInt("110100")<= j && j<= Integer.parseInt("120059"))
											{
												point = new BigDecimal(3);
											}
											else
											{
												point = new BigDecimal(.5);
											}
										}
										else
										{
											Des = "No";  
										}
								}
									
								}
								
							}
							else ///non-regional Employee 
							{
								String time1 = "090100";
								Integer i = Integer.parseInt(time1);
								//shyamal : if tour exist for 2nd half then late consider after 9 am
								if(tour>0 && j<TourTime)
								{
									if (j > i)
									{
										Des = "Yes";
										
										if(i <= j && j <= Integer.parseInt("100059"))
										{
											point = new BigDecimal(1);
										}
										else if(Integer.parseInt("100100")<= j && j<= Integer.parseInt("110059"))
										{
											point = new BigDecimal(2);
										}
										else if(Integer.parseInt("110100")<= j && j<= Integer.parseInt("120059"))
										{
											point = new BigDecimal(3);
										}
										else
										{
											point = new BigDecimal(.5);
										}
									}
									else
									{
										Des = "No";  
									}
								}
								//shyamal : if tour exist for 1st half then late consider after 1.30 pm
								
								else if(tour>0 && j>TourTime)
								{
									String time2 = "133100";
									Integer k = Integer.parseInt(time2);
									
									if(j>k)
									{
										Des = "Yes";
										if(k <= j && j <= Integer.parseInt("143059") )
										{
											point = new BigDecimal(1);
										}
										else if(Integer.parseInt("143100") <= j)
										{
											point = new BigDecimal(2);
										}
									}
									else
									{
										Des = "No";
									}
								}
								//end
								else
								{
									if (j > i)
									{
										Des = "Yes";
										
										if(i <= j && j <= Integer.parseInt("100059"))
										{
											point = new BigDecimal(1);
										}
										else if(Integer.parseInt("100100")<= j && j<= Integer.parseInt("110059"))
										{
											point = new BigDecimal(2);
											
										}
										else if(Integer.parseInt("110100")<= j && j<= Integer.parseInt("120059"))
										{
											point = new BigDecimal(3);
										}
										else
										{
											point = new BigDecimal(.5);
										}
									}
									else
									{
										Des = "No";  
									}
								}
							}
						}
						else
						{
							Des = "No";
						}
					}
					
					///////////////////////////For holiday/////////////////////////////
					
					String orgsql = "select coalesce(org_id,ad_org_id) from hr_employee where value ='"+work_no+"' ";
					int empOrg_ID = DB.getSQLValue(get_TrxName(), orgsql);
					
					nsql = new StringBuffer("");
					nsql.append(" select name as hday,date1,to_char(date1, 'day') as day"+
							" from c_nonbusinessday"+
							" where (trunc(date1) between '"+minen+"' and '"+minen+"')"
							+"  and ("+empOrg_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"
									+ "");
					
					System.out.println("Holiday Count:" +nsql);
				try {	
					pstmt2 = DB.prepareStatement(nsql.toString(), get_TrxName());
					rset4 = pstmt2.executeQuery();
				
					if(rset4.next())
					{
						//=========by ayesha @22Nov2023@ for roster
						if(rosterexist) {
							if(minentry.getDay() != maxentry.getDay()) {
								
								System.out.println(minentry);
								String mindateOnly = sdf.format(minentry);
								mindateOnly = mindateOnly.concat(" 23:59:59");
								java.sql.Timestamp minentry_ts = Timestamp.valueOf(mindateOnly);
								
								System.out.println("\n minentry_ts.getHours(): " +minentry_ts.getHours());
								System.out.println("\n minentry.getHours(): " +minentry.getHours());
																
								long timeDifference = minentry_ts.getHours() - minentry.getHours();
								timeDifference=timeDifference+maxentry.getHours();
								Des = String.valueOf(timeDifference);
								
							}else {
								long timeDifference = maxentry.getHours() - minentry.getHours();
								Des = String.valueOf(timeDifference);
							}							
						
						}else {
							//end
							long timeDifference = maxentry.getHours() - minentry.getHours();
							Des = String.valueOf(timeDifference);
						}
					}
				}catch (Exception e) {
					e.printStackTrace();
				}
				finally {
					DB.close(rset4, pstmt2);
					rset4=null;pstmt2=null;
				}

					if(name.compareTo("Friday")==0 && !rosterexist)
					{
						long timeDifference = maxentry.getHours() - minentry.getHours();
						Des = String.valueOf(timeDifference);
					}
                    if(isregionalEmp && ((day_of_wk== 7 && week_of_mnt==2) || (day_of_wk== 7 && week_of_mnt==4) || (day_of_wk== 7 && week_of_mnt==5)))
					{
						long timeDifference = maxentry.getHours() - minentry.getHours();
						Des = String.valueOf(timeDifference);
					}
				
					/*
					 * by ayesha weekend for roster
					 */
					if(rosterexist) {
						if(shiftStartTime==null) {
							
							if(minentry.getDay() != maxentry.getDay()) {
								
								System.out.println(minentry);
								String mindateOnly = sdf.format(minentry);
								mindateOnly = mindateOnly.concat(" 23:59:59");
								java.sql.Timestamp minentry_ts = Timestamp.valueOf(mindateOnly);
								
								System.out.println("\n minentry_ts.getHours(): " +minentry_ts.getHours());
								System.out.println("\n minentry.getHours(): " +minentry.getHours());
																
								long timeDifference = minentry_ts.getHours() - minentry.getHours();
								timeDifference=timeDifference+maxentry.getHours();
								Des = String.valueOf(timeDifference);
								
							}else {
								long timeDifference = maxentry.getHours() - minentry.getHours();
								Des = String.valueOf(timeDifference);
							}																			
						}
					}
					//end
				try {
					Timestamp createddate=new Timestamp(System.currentTimeMillis());
					/*
					stmtsql3 = DB.prepareStatement("insert into HR_HOSwSummery"
							+ "(work_no,minentry,maxentry,late,dept,point,card_no,created,updated,createdby,updatedby) "
							+ "values('"+work_no+"','"+minentry+"','"+maxentry+"','"+Des+"','ALOC','"+point+"','"+RecordType+"','"+createddate+"','"+createddate+"','"+login_user_ID+"','"+login_user_ID+"') ");
					System.out.println("\nExecuting query: " +stmtsql3);
					int a=stmtsql3.executeUpdate();
					if( a !=0)
					{
						count++;
					}
					*/
					
					X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(),0,get_TrxName());
                    hosw.setWorkNo(work_no);
                    hosw.setMinentry(minentry);
                    hosw.setMaxentry(maxentry);
                    hosw.setLate(Des);
                    hosw.setDept("ALOC");
                    hosw.setPoint(point);
                    hosw.setCardNo(RecordType);
                    if(hosw.save()) {
                    	count++;
                    }
					
					
				}catch (Exception e) {
					e.printStackTrace();
				}
				finally {
					DB.close(stmtsql3);
					stmtsql3=null;
				}
				}
			}catch (Exception e) {
				e.printStackTrace();
			}
			finally {
				DB.close(rs, pstmt);
				rs=null;pstmt=null;
			}
			}	
			/*	PreparedStatement pstmtAUpdate=null;
				ResultSet rsetAUpdate=null;
				try {

				String sqlAttenUpdate="select hr_period_id,startdate from hr_period "
						+ " where periodno<=12  and startdate between (select distinct startdate from hr_period "
						+ " where periodno<=12  and '"+mdate+"'  between startdate and enddate) and now() order by hr_period_id";
					
					pstmtAUpdate = DB.prepareStatement(sqlAttenUpdate.toString(), get_TrxName());
					rsetAUpdate = pstmtAUpdate.executeQuery();
						while(rsetAUpdate.next())
						{
							int period_id= rsetAUpdate.getInt(1);
							Timestamp periodstartdate=rsetAUpdate.getTimestamp(2);
							System.out.println("Period id:"+period_id);
							if(period_id>0)
							Update_HRAttenndance(empCode,periodstartdate,isregionalEmp);
						}
					}catch (Exception ex) {
						ex.printStackTrace();
					}
					finally
					{
						DB.close(rsetAUpdate,pstmtAUpdate);
						rsetAUpdate=null;pstmtAUpdate=null;
					}*/
		}catch (Exception e) {
			e.printStackTrace();
		}finally {
			DB.close(rset, stmtcurgen);
			rset=null;stmtcurgen=null;
		}
	///}
	System.out.println(count + " rows are inserted HR_HOSwSummery table");
	System.out.println("completed");
}	
	
	
	@SuppressWarnings("deprecation")
	private void Update_HRAttenndance(String work_no, Timestamp minentry, boolean isregionalEmp) throws SQLException {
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

		BigDecimal totPeriodDays=Env.ZERO;
		
		BigDecimal rosterWeekend=Env.ZERO;
		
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
			sql.append("SELECT hr_period_id,startdate,enddate from hr_period where '"+date+"' between startdate  and enddate ");
			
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
			if(HDLP==null) HDLP=Env.ZERO;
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
						+ " and date1 between '"+startdate+"' and '"+enddate+"' "
						+ " and t_hr_shift_id in(select t_hr_shift_id from t_hr_shift where value='W')";
				
				rosterWeekend=DB.getSQLValueBD(get_TrxName(), sqlWeekend);
				if(rosterWeekend==null) rosterWeekend=Env.ZERO;
				
				if(rosterWeekend.compareTo(Env.ZERO)==1)
				{
					fday=rosterWeekend;
				}

			///end roster Duty
			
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
								") as p where sl not in(1,3)) "+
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
			BLVCnt=bridgeLeave(startdate, enddate, HR_Employee_ID,empAD_Org_ID);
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
					   "  and ("+empAD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"+
					   " )as h "+ //where h.day not like '%friday%'"+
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
						" and to_char(minentry,'day') not like '%friday%')as f)as f1"+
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
				X_HR_Attendance HRAttendance = new X_HR_Attendance(getCtx(),HR_Attendance_ID,null);
				AttendanceID=HRAttendance.getHR_Attendance_ID();
				System.out.println("object created");
				if (!HRAttendance.isProcessed()) //priyanka,May 8
				{
				HRAttendance.setPresent(present);
				
				if(rosterWeekend.compareTo(Env.ZERO)==1)
				{
					HRAttendance.setWeeklyHoliday(fday);
					HRAttendance.setFestivalHoliday((hday.subtract(hdayp)).subtract(lvOnFH));
					HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add(fday).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				}
				else
				{
					HRAttendance.setWeeklyHoliday((fday.add(sday)).subtract(FHS).subtract(BLVCnt));
					HRAttendance.setFestivalHoliday((hday.subtract(hdayp)).subtract(lvOnFH));
					HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				}
				BigDecimal totaldays=present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH)).add(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave()).add(HRAttendance.getMaternityLeave()).add(HRAttendance.getMedicalLeave()).add(HRAttendance.getOtherLeave1()).add(HRAttendance.getOtherLeave2()));	
				Boolean is_Save=HRAttendance.save();
				}
			}
			else
			{
				System.out.println("----------Attendance Processing----------");
				X_HR_Attendance HRAttendance = new X_HR_Attendance(getCtx(),0,null);
				
				HRAttendance.setAD_Org_ID(AD_Org_ID);
				HRAttendance.setIsActive(active);
				HRAttendance.setValue(work_no);
				HRAttendance.setHR_Period_ID(HR_Period_ID);
				HRAttendance.setHR_Employee_ID(HR_Employee_ID);;
				HRAttendance.setProcessing(false);
				HRAttendance.setPresent(present);
				if(rosterWeekend.compareTo(Env.ZERO)==1)
				{
					HRAttendance.setWeeklyHoliday(fday);
					HRAttendance.setFestivalHoliday((hday.subtract(hdayp)).subtract(lvOnFH));
					HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add(fday).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				}
				else
				{
				HRAttendance.setWeeklyHoliday((fday.add(sday)).subtract(FHS).subtract(BLVCnt));
				HRAttendance.setFestivalHoliday((hday.subtract(hdayp)).subtract(lvOnFH));
				HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				}
				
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
				if(rosterWeekend.compareTo(Env.ZERO)==1)
				{
					HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add(fday).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				}
				else
				{
					HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				}
				BigDecimal totaldays=present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH)).add(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave()).add(HRAttendance.getMaternityLeave()).add(HRAttendance.getMedicalLeave()).add(HRAttendance.getOtherLeave1()).add(HRAttendance.getOtherLeave2()));	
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
		Timestamp createddate=new Timestamp(System.currentTimeMillis());
		/*
		PreparedStatement sqlInsert = DB.prepareStatement("insert into HR_HOSwSummery
		(work_no,minentry,maxentry,late,remarks,created,updated,createdby,updatedby) values
		('"+value+"','"+minDate+"','"+maxDate+"','"+leavetype+"','"+remark+"','"+createddate+"','"+createddate+"','"+login_user_ID+"','"+login_user_ID+"')");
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

	@SuppressWarnings("deprecation")
	private void CheckDataCard(int node_no) throws ParseException {
		
		int count1=0;
		ResultSet rs=null;
		PreparedStatement pstmt1=null;
		try {
			loadMySqlDriver();
			connectToDatabase();
			
			ResultSet rset1=null;
			PreparedStatement sql = null;
			PreparedStatement sql1,sql2;
			String dt2 = null;
			Timestamp CheckedDate = null;
			Timestamp ExistDate = null;

					sql2 = DB.prepareStatement("select max(dt_date) from HR_HOSwape where dept like '%ALOC%' and node_no="+node_no); //=== and node_no="+node_no is added by shusmita on 26-08-15
					rset1 = sql2.executeQuery();
					while(rset1.next())
					{
						ExistDate = rset1.getTimestamp(1);
						System.out.println(ExistDate);
						if(ExistDate== null)
						{
							String s = "2005-10-10 10:10:10";

							SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
							java.util.Date date = sdf.parse(s);
							java.sql.Timestamp dat1 = new java.sql.Timestamp(date.getTime());
							ExistDate = dat1;
						}
					}
					
					sql2.close();
					rset1.close();
					rset1=null;
					
						Timestamp DTData = null;
						String NSql = null;
						
						NSql = "Select FROM_UNIXTIME(timestamp),employeeID,deviceID from " 
							+ " Attendance_Record  "
							//+ " Where FROM_UNIXTIME(timestamp) >= '"+ExistDate+"' "
							+ " Where timestamp >= UNIX_TIMESTAMP('"+ExistDate+"') " 
							+ " and deviceID = "+node_no+" ";
						
						pstmt1 = con.prepareStatement(NSql);		
						rs = pstmt1.executeQuery();
						
						while(rs.next())
						{
							String w_no1 = rs.getString(2);
							String w_no = w_no1.substring(w_no1.length() - 7,w_no1.length());
							
						// add by shyamal 04-06-14: who are not exist in this DB their swap entry will skip to inset in this DB. 
							String p="select AD_Org_ID from hr_employee where value='"+w_no+"'";
							int orgId=DB.getSQLValue(null, p);
							if(orgId<=0) continue;
						//end shyamal	
							int DeviceID = rs.getInt(3);
							DTData = rs.getTimestamp(1);
							
							
							if(DTData!=null  && w_no != null)
							{
								try{//priyanka@28sep
									sql=DB.prepareStatement("insert into HR_HOSwape(node_no,work_no,dt_date,dept) values('"+DeviceID+"','"+w_no+"','"+DTData+"','ALOC')");
									sql.executeUpdate();
									count1++;
									System.out.println("Swipe data inserting for node "+node_no);
								}
								catch(Exception e)
								{
									System.out.println(e);
								}
							}
							sql.close();
						}
			System.out.println("Successful Swipe updated for node "+node_no);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally
		{
			DB.close(rs,pstmt1);
		}
	}

	private boolean connectToDatabase() throws SQLException {
		// TODO Auto-generated method stub
		String connectionUrl = "jdbc:mysql://172.16.253.253:3306/Attendance";
		try {
			con = DriverManager.getConnection(connectionUrl,"attend", "d@nc3");
			System.out.println(con);
			System.out.println(Level.INFO);
			log.log(Level.INFO, "Connected to database OK");
			return true;
		} catch (SQLException e) {
			log.log(Level.SEVERE,"Cannot connect to database, reason:" + e.toString());
			System.out.println("can not connect to database" +e.toString());
			throw e;
		}
		
	}

	private boolean loadMySqlDriver() throws SQLException {
		try {
			Class.forName("com.mysql.jdbc.Driver");
			System.out.println(Level.INFO);
			log.log(Level.INFO, "Loaded driver OK");
			return true;
		} catch (Exception e) {
			log.log(
					Level.SEVERE,
					"Cannot load the driver, reason:"
							+ e.toString()
							+ "Probably the JData4_0.jar is not in the classpath");
			throw new SQLException(e.toString());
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
	
	/** Method added by shyamal on 08-07-14:
	 * update: 17-10-2019
	 * If regional employee then consider friday and saturday(except 1 and 3)
	 * If non regional employee then consider only friday 
	 */
	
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
					getWeekDayAndMonth(FHS);
					if(day_of_wk==6 || (day_of_wk==7 && (week_of_mnt==2 || week_of_mnt==4 || week_of_mnt==5)))
					{
						FHS2 = FHS2.add(new BigDecimal(1));
					}
				}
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
	 private BigDecimal bridgeLeave(Timestamp startdate,Timestamp enddate,int HR_Employee_ID, int AD_Org_ID) throws SQLException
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
			   "  and ("+AD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"+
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
	 private BigDecimal leaveOnFestivalHoliday(Timestamp startdate,Timestamp enddate,int HR_Employee_ID, int AD_Org_ID) throws SQLException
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
	 		
	 		String SqLvAndFH="select count(date1) as num from (select date1,to_char(date1, 'day') as day  from c_nonbusinessday"
	 				+ " where date1 between '"+d1+"'  and '"+d2+"' and to_char(date1, 'day') not like '%saturday%'"
	 				+"  and ("+AD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"
	 						+ " ) as p";
	 		LvAndFHCnt1=DB.getSQLValueBD(null, SqLvAndFH);
	 		LVAndFHCnt=LVAndFHCnt.add(LvAndFHCnt1);
	 		
	 		String SqlLvAndFHOnSaturday="select count(date1) as num from (select date1,to_char(date1, 'day') as day "
	 				+ " from c_nonbusinessday where date1 between '"+d1+"'  and '"+d2+"' and to_char(date1, 'day') like '%saturday%'"
	 				+"  and ("+AD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"
	 						+ ") as p";
	 		LvAndFHOnSaturdayCnt1=DB.getSQLValueBD(null, SqlLvAndFHOnSaturday);
	 		if(LvAndFHOnSaturdayCnt1.compareTo(Env.ZERO)==1) 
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
	 
	 private boolean rosterExist(String empID,String date)
	 {
		 boolean roster=false;
		 String sql="select r.t_hr_shift_id as hr_employee_id from t_hr_roster r "
		 		+ " join hr_employee e on(r.hr_employee_id=e.hr_employee_id)"
				+ " where r.hr_employee_id in (select hr_employee_id from hr_employee ee where ee.value='"+empID+"') and trunc(r.date1)::date ='"+date+"'";
				//+ " and t_hr_shift_id!=(select t_hr_shift_id from t_hr_shift where trim(value)='W')";
		 int Employee_ID=DB.getSQLValue(get_TrxName(), sql);
		 if(Employee_ID>0) roster=true;
		 return roster;
	 }
	 		
	static String shiftStartTime=null;
	static String shiftEnfTime=null;
	 private void rosterDetails(String empID,String date) throws Exception
	 {
		 shiftStartTime=null;
		 shiftEnfTime=null;
			
		 String sql="select r.hr_employee_id,e.value as empid,r.t_hr_shift_id,s.name as shift,trim(s.value) as shiftvalue,"
		 		+ " date1::date as date1,starttime::time as sftstarttime,endtime::time as sftendtime"
		 		+ " from t_hr_roster r"
		 		+ " join hr_employee e on(r.hr_employee_id=e.hr_employee_id)"
		 		+ " join t_hr_shift s on(r.t_hr_shift_id=s.t_hr_shift_id)"
				+ " where r.hr_employee_id in(select hr_employee_id from hr_employee ee where ee.value='"+empID+"') and trunc(r.date1)::date ='"+date+"'"
				+ " and r.t_hr_shift_id not in(select t_hr_shift_id from t_hr_shift where trim(value)='W')";
		 PreparedStatement pstmtRoster = null;		
		 ResultSet rsRoster = null;
		 try{
			 pstmtRoster = DB.prepareStatement(sql, get_TrxName());
			 rsRoster = pstmtRoster.executeQuery();
			
			if(rsRoster.next())
			{
				shiftStartTime=rsRoster.getString("sftstarttime");
				shiftEnfTime=rsRoster.getString("sftendtime");
				String shiftvalue=rsRoster.getString("shiftvalue");
				String empid=rsRoster.getString("empid");
				if(shiftvalue.equals("W"))
				{
					shiftStartTime=null;
					shiftEnfTime=null;
				}
			}
		 } catch (Exception e) {
			 e.printStackTrace();
		 }
		 finally{
			 DB.close(rsRoster, pstmtRoster);
			 rsRoster=null;pstmtRoster=null;
		 }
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
		 String sql ="select count(*) from hr_employee where value ='"+empID+"' and (ad_org_id in(1000110,1000256,1000267,1000304) or org_id in(1000110,1000256,1000267,1000304))";
		 int emp=DB.getSQLValue(get_TrxName(), sql);
		 if(emp==1) isregionalEmp=true;
		 return isregionalEmp;
	 }
}
