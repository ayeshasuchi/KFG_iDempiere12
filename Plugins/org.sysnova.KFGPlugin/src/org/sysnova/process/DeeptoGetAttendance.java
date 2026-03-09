package org.eevolution.process;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Language;
import org.eevolution.model.X_HR_Attendance;
import org.eevolution.model.X_HR_HOSwSummery;
import org.eevolution.model.X_HR_Period;

/**
 * GetAttendance(2nd process)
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
  *  * @21oct2024 org wise holiday changes@by ayesha @  c_nonbusinessday ,regexp_split_to_table

*/
public class DeeptoGetAttendance extends SvrProcess {

	//@Override
	String RecordType="S";
	private static Connection con=null;
	static Connection conn=null;
	private static ResultSet rset=null;
	private static Driver driver=null;
	private final static String remoteIP = "172.16.253.111"; //"192.168.152.105";
	private final static String userName = "personal";  //"Administrator";  
	private final static String password = "wub105";      // "password"    
	private final static String DNS = "RMS_A";
	//private static ArrayList<Integer> runList = new ArrayList<Integer>();
	
	static PreparedStatement sql1;
	
	int login_user_ID=0; // by ayesha @19Sep2023@
	
	/*
	 * by ayesha @08oct2023
	 */
	private BigDecimal m_AD_Org_ID=Env.ZERO;
	private java.util.Date dateFrom;
	private java.util.Date dateTo;
	//end
	
	protected void prepare() {
		

		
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
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		 
	    }
	
		
	}

	@Override
	protected String doIt() throws Exception {
		// TODO Auto-generated method stubWorking_Days
		login_user_ID=Env.getAD_User_ID(Env.getCtx()); // by ayesha @19Sep2023@
		CheckDataCard();
		GetDataCard();
		String msg ="completed";
		return msg;
	}

	@SuppressWarnings("deprecation")
	private void GetDataCard() throws Exception, ParseException {//ayesha@31oct2024@
		ResultSet rset=null;
		String sql;
		PreparedStatement sql1;
		ResultSet rt;
		//PreparedStatement sql2 = null;
		ResultSet rset1;
		ResultSet rset2=null;
		int count = 0;
		String Des = null,time11 = null;
		StringBuffer nsql = new StringBuffer("");
		PreparedStatement pstmt=null;
		ResultSet rset3=null;
		ResultSet rset4=null;
			
			ResultSet rs=null;
		///	sql1 = DB.prepareStatement("select * from HR_HOSwape order by dt_date,card_no asc"); //sort HR_HOSwape table
		///	rt = sql1.executeQuery();
			
		///	if(rt.next())
		///	{
			
			/*  blocked by ayesha@09oct2023
			sql1 = DB.prepareStatement("select max(maxentry) from HR_HOSwSummery where dept like '%DPTO%'", get_TrxName());
			rset1= sql1.executeQuery();
			sql1 = DB.prepareStatement("select max(dt_date) from HR_HOSwape where dept like '%DPTO%'", get_TrxName());
			rset2 = sql1.executeQuery();
			*/
			PreparedStatement stmt=null;
			PreparedStatement stmtcurgen = null;;;
			ResultSet rset_d=null;
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			String datemFrom = sdf.format(dateFrom);
			String datemTo = sdf.format(dateTo);
			String date3From = datemFrom.concat(" 00:00:00");
			String date4To = datemTo.concat(" 23:59:59");
			String sqld="delete from HR_HOSwSummery where trunc(minentry::date) "
					+ " between '"+date3From+"' and '"+date4To+"'  and dept like '%DPTO%'  "
							+ " and card_no='S' ";// and work_no='"+empCode+"'";
			if(m_AD_Org_ID.compareTo(Env.ZERO)==1)
			{
				sqld="DELETE from HR_HOSwSummery WHERE HR_HOSwSummery_id in " + 
						"( " + 
						"SELECT HR_HOSwSummery_id  FROM HR_HOSwSummery " + 
						"join hr_employee e on(e.value=work_no) where trunc(minentry::date) between '"+date3From+"' and '"+date4To+"'  "
								+ " and  dept like '%DPTO%' "
								+ " and card_no='S'  and (e.ad_org_id="+m_AD_Org_ID+" or e.org_id="+m_AD_Org_ID+")" + 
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
					"and dept like '%DPTO%' order by work_no, dt_date::date "+ 
					") as p order by work_no, dtdate");
			
			if(m_AD_Org_ID.compareTo(Env.ZERO)==1)
			{
				sql=("SELECT distinct dtdate ,work_no " + 
						"from ( "+ 
						"SELECT trunc(dt_date)::date AS dtdate ,work_no " + 
						"FROM HR_HOSwape join hr_employee e on(e.value=work_no) where dt_date between '"+date3From+"' and '"+date4To+"' " + 
						"and dept like '%DPTO%' and (e.ad_org_id="+m_AD_Org_ID+" or e.org_id="+m_AD_Org_ID+")  order by work_no, dt_date::date "+ 
						") as p order by work_no, dtdate");
			}
		
			//if(rset1.next() && rset2.next())		//to stop repeated values in HR_HOSwSummery and run for new data //blocked by ayesha@09oct2023
			/*
			stmtcurgen = DB.prepareStatement(sql, get_TrxName());
			rset_d = stmtcurgen.executeQuery();
			while(rset_d.next())
			{
				//java.util.Date mdate = rset1.getTimestamp(1);
				//java.util.Date mdate = rset1.getDate(1);
				java.util.Date mdate = rset_d.getDate(1);
				System.out.println(mdate);
				if(mdate==null)
				{
					java.text.DateFormat df = new SimpleDateFormat("yyyy-mm-dd");
					mdate = df.parse("2007-5-27");

				}
				
			 
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); //
				String datem = sdf.format(mdate);
				String date3 = datem.concat(" 01:01:01");
				String date4 = datem.concat(" 23:59:59");
				String sqld="delete from HR_HOSwSummery where minentry between '"+date3+"' and '"+date4+"'  and dept like '%DPTO%'";
				PreparedStatement stmt=null;
				stmt=DB.prepareStatement(sqld, get_TrxName());
				stmt.executeUpdate();
				stmt.close();
				 
			
			
			sql=("SELECT distinct to_date(CAST(EXTRACT(YEAR FROM dt_date) AS VARCHAR) ||'-'|| CAST(EXTRACT(MONTH FROM dt_date) AS VARCHAR) || '-' || CAST(EXTRACT(DAY FROM dt_date) AS VARCHAR),'YYYY-MM-dd') AS timestamp ,card_no,work_no FROM HR_HOSwape where dt_date >= '"+mdate+"' " +
					" and  dept like '%DPTO%' order by to_date(CAST(EXTRACT(YEAR FROM dt_date) AS VARCHAR) ||'-'|| CAST(EXTRACT(MONTH FROM dt_date) AS VARCHAR) || '-' || CAST(EXTRACT(DAY FROM dt_date) AS VARCHAR),'YYYY-MM-dd');");
			
			*/
			PreparedStatement curgen = null;
			curgen = DB.prepareStatement(sql, get_TrxName());
			rset = curgen.executeQuery();
			while(rset.next())
			{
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
				
				
				
				//ayesha@31oct2024@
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
				    				        
				    long l1=shiftStartDate.getTime()-(7200000); // 2hour@ayesha@somrat bhaiya asked prev 3600000 @08april2025@ // 1 hour  3600000 ms (in time)
				    long l2=shiftStartDate.getTime()+(46800000); // 13 hours 46800000 ms // 11 hour  39600000 ms (out time)
				    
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
//				sql1 = DB.prepareStatement("select dc.card_no,min(dt_date),max(dt_date),dc.work_no "
//							+	" from HR_HOSwape dc " 
//							+	" where dc.dt_date between '"+date1+"' " 
//							+	" and '"+date2+"'" 
//							+	" and dc.card_no= '"+id+"' and dept = 'HR' and work_no != null" 
//							+	" group by dc.card_no,dc.work_no");
				
				nsql.append("select min(dt_date),max(dt_date),dc.work_no " +
							" from HR_HOSwape dc " +
							" where dc.dt_date between '"+date1+"' " +
							" and '"+date2+"'" +
							" and dc.work_no= '"+work_no1+"' " +
						    " group by dc.work_no");
				System.out.println(nsql);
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
					//String time = minentry.getHours() + "" +minentry.getMinutes();
					//SimpleDateFormat formatter = new SimpleDateFormat("HHmmss");
					//String dt2 = formatter.format(time);
					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HHmmss");
					String dt2 = formatter.format(minentry);
					BigDecimal point = Env.ZERO;
					
					
					Calendar calendar = Calendar.getInstance();
					calendar.setTime(minentry);
			        System.out.println(calendar.get(Calendar.DAY_OF_WEEK));
					Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
					System.out.println("day ok wk" +day_of_wk);
					
					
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
					stmt = DB.prepareStatement(sqld1, get_TrxName());
					try {
						ResultSet rs4 = stmt.executeQuery();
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
				
						rs4.next();
						stmt.close();
						stmt = null;
					} catch (SQLException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
					///shyamal 25-06-14: if .5 day tour exist then swipe is late or not.
					String sqlTourPresent="Select count(late),minentry::time from HR_HOSwSummery where work_no= '"+work_no+"'  and trunc(minentry) = '"+minen+"' and late like '%Tour%' group by minentry";	
					   int tour=0;
					   String newString=null;
					   Integer TourTime=0;
					   PreparedStatement pstmtTorP=null;
					   ResultSet rsTotP=null;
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
					
					Integer j = Integer.parseInt(time11);
					
					//ayesha@31oct2024@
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
					if((day_of_wk!= 7 ) && (day_of_wk!= 6))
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
					else if(day_of_wk == 6)
					{
						Des = "No";
						
					}
					else if(day_of_wk == 7)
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
				}
					
					
					
					PreparedStatement pstmt2=null;
					
						sqld = null;
						sqld="delete from HR_HOSwSummery where work_no= '"+work_no+"'" +
							 " and trunc(minentry) = '"+minen+"'" +
							 " and dept like '%DPTO%'";
							 ///" and late not like '%LV%' and  late not like '%MAL%' and late not like '%OL%'";
						
						stmt = null;
						stmt=DB.prepareStatement(sqld, get_TrxName());
						stmt.executeUpdate();
						stmt.close();
						stmt = null;
						
						
						
//					}
//					rset3.close();
//					pstmt2.close();
//					
					
					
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
				
					rset4.close();
					pstmt2.close();
					
					
					
					
					if(name.compareTo("Friday")==0)
					{
						long timeDifference = maxentry.getHours() - minentry.getHours();
						Des = String.valueOf(timeDifference);
						//Des = "No";
						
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
					
					Timestamp createddate=new Timestamp(System.currentTimeMillis());
					/* blocked and changed by ayesha@15aug2024@
					sql2 = DB.prepareStatement("insert into HR_HOSwSummery
					(work_no,minentry,maxentry,late,dept,point,card_no,created,updated,createdby,updatedby) 
					values('"+work_no+"','"+minentry+"','"+maxentry+"','"+Des+"','DPTO','"+point+"','"+RecordType+"','"+createddate+"','"+createddate+"','"+login_user_ID+"','"+login_user_ID+"') ", get_TrxName());
					System.out.println("\nExecuting query: " +sql2);
					int a=sql2.executeUpdate();
					//if(mdate.compareTo(minen)!=0)
					if( a !=0)

					{
						count++;
					}
					if(sql2 != null)
						sql2.close();
					*/
					
					//DB.close(rs);
					
					X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(),0,get_TrxName());
                    hosw.setWorkNo(work_no);
                    hosw.setMinentry(minentry);
                    hosw.setMaxentry(maxentry);
                    hosw.setLate(Des);
                    hosw.setDept("DPTO");
                    hosw.setPoint(point);
                    hosw.setCardNo(RecordType);
                    if(hosw.save()) {
                    	count++;
                    }
                    //end by ayesha
				
					/**
					 * Attendance calculation is required to be changed for Deepto. 
					 */
				///	Update_HRAttenndance(work_no,minentry);
					
					
				}
				if(pstmt!=null) pstmt.close();
				if(rs!=null) rs.close();
				
				/*if (sql2 != null)
					sql2.close();
				if(sql1 != null)
					sql1.close();
				if(pstmt != null)
					pstmt.close();
				*/
				//sql.close();
				
			}
			/*
			if(curgen!=null) curgen.close();
			if(rset!=null) rset.close();
			}
			*/
			//if(sql1 != null) sql1.close();
			///if (rset1!=null) rset1.close();
			DB.close(rset_d, stmtcurgen);
			rset_d=null;stmtcurgen=null;
			//if(sql2!=null ) sql2.close();
			if(rset2!=null) rset2.close();
			
		///	rt.close();
		///	rset1.close();
		///	rset2.close();
			System.out.println(count + " rows are inserted HR_HOSwSummery table");
			System.out.println("completed");
		
		}	
		
///	}
	
	
	@SuppressWarnings("deprecation")
	private void Update_HRAttenndance(String work_no, Timestamp minentry) throws SQLException {
		// TODO Auto-generated method stub
		int AttendanceID=0;
		StringBuffer sql = new StringBuffer("");
		//Trx trx = null;
		//trx = Trx.get(get_TrxName(), true);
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
		Integer empAD_Org_ID = 0;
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
		sql.append("Select HR_Employee_ID,AD_Org_ID,HR_Job_ID,HR_Department_ID,StartDate,coalesce(org_id,ad_org_id) from hr_employee where value ='"+work_no+"'");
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
				empAD_Org_ID =  rs.getInt(6);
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
//			sql1=DB.prepareStatement("select count(late) from HR_HOSwSummery where   cast('"+minentry+"' as date)"
//						+ " between '"+startdate+"' and '"+enddate+"'"
//						+ " and work_no = '"+work_no+"'"
//						+ " and late not like '%LV%' and  late not like '%MAL%'");
			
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
			//sql1.close();
			
//			if (HR_Employee_ID == 1007495)
//			{
//				System.out.println("problem");
//			}
			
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
			 * Returns number of Friday  worked or tour  and deduct from total number of Friday and increase total present days.
			 */
			
			sql = new StringBuffer("");
			sql.append(" select hr_employee_id,sum(h) as fridaylieu"+
					   " from ( select 1 as a,hr_employee_id," +
					   //"case when cast(late as int) >= 6 then 1 else .5 end as h"+
					   " case when (late != 'Tour' and cast(late as int) >= 6) then 1 when late= 'Tour' then 1 else .5 end as h "+
					   " from ( select late as late,hr_employee_id,to_char(minentry,'day'),minentry"+
					   " from  hr_hoswsummery as hrs"+
					   " left join hr_employee as hre on (hrs.work_no = hre.value)"+
					   " join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"+
					   " join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"+
					   " where (hre.hr_employee_id = '"+HR_Employee_ID+"') and"+
					   " (trunc(minentry) between '"+startdate+"'  and '"+enddate+"')"+
					   " and late != 'Yes' and late != 'No'and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'"+ // and late not like '%Tour%'"+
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
			FHS= HolidayOnSaturday(startdate,enddate,HR_Employee_ID,sday,esday,empAD_Org_ID);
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
				X_HR_Attendance HRAttendance = new X_HR_Attendance(getCtx(),HR_Attendance_ID, get_TrxName());
				AttendanceID=HRAttendance.getHR_Attendance_ID();
				System.out.println("object created");
				if (!HRAttendance.isProcessed()) //priyanka,May 8
				{
				HRAttendance.setPresent(present);
				HRAttendance.setWeeklyHoliday((fday.add(sday)).subtract(FHS).subtract(BLVCnt));
				HRAttendance.setFestivalHoliday((hday.subtract(hdayp)).subtract(lvOnFH));
				HRAttendance.setUnauthorizedAbsent(totPeriodDays.subtract(present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH))).subtract(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave().add(HRAttendance.getMaternityLeave().add(HRAttendance.getMedicalLeave().add(HRAttendance.getOtherLeave1().add(HRAttendance.getOtherLeave2())))))));
				
				BigDecimal totaldays=present.add((fday.add(sday)).subtract(FHS).subtract(BLVCnt)).add((hday.subtract(hdayp)).subtract(lvOnFH)).add(HRAttendance.getAnnualLeave().add(HRAttendance.getCasualLeave()).add(HRAttendance.getMaternityLeave()).add(HRAttendance.getMedicalLeave()).add(HRAttendance.getOtherLeave1()).add(HRAttendance.getOtherLeave2()));	
			//when any advanced leave is exist and swipe is also exist for same date the no.of  totaldays> period days resulting exception 
			///	if(totaldays.compareTo(totPeriodDays)==-1 || totaldays.compareTo(totPeriodDays)==0)
			///	{
				Boolean is_Save=HRAttendance.save();
			///	if(is_Save==false)
			///		throw new AdempiereException("Data Not Updated in HR_Attendance For employee" +rs.getInt(1));
			///	}
			///	else
			///	{
			///		throw new AdempiereException("Data not inserted in HR_Attendance For employee" +rs.getInt(1));
			///	}	
				}
				
			}
			else
			{
				System.out.println("----------Attendance Processing----------");
				X_HR_Attendance HRAttendance = new X_HR_Attendance(getCtx(),0, get_TrxName());
				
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
			///	if(totaldays.compareTo(totPeriodDays)==-1 || totaldays.compareTo(totPeriodDays)==0)
			///	{
				Boolean is_Save=HRAttendance.save();
				AttendanceID=HRAttendance.getHR_Attendance_ID();
			///	if(is_Save==false)
			///		throw new AdempiereException("Data not inserted in HR_Attendance For employee" +rs.getInt(1));
			///	}
			///	else
			///	{
			///		throw new AdempiereException("Data not inserted in HR_Attendance For employee" +rs.getInt(1));
			///	}	
				
				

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
			///DB.close(pstmt);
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
		
	String sqlLV="select value,servicedate minentry,(((servicedate+round(leavetaken)-1))::timestamp) maxentry,leavetype late,leavetaken,description remark,AD_Org_ID from hr_history where hr_employee_id="+HR_Employee_ID+" and servicedate between '"+startdate+"'  and '"+enddate+"' and type='V' and processed='Y' and leavetype not in('ALL','CLL','ULL') order by servicedate"; 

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
			X_HR_Attendance HRAttendance = new X_HR_Attendance(getCtx(),AttendanceID, get_TrxName());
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
			///	if(totaldays.compareTo(totPeriodDays)==-1 || totaldays.compareTo(totPeriodDays)==0)
			///	{
				Boolean is_Save=HRAttendance.save();
				AttendanceID=HRAttendance.getHR_Attendance_ID();
			///	if(is_Save==false)
			///		throw new AdempiereException("Data not inserted in HR_Attendance For employee" +rs.getInt(1));
			///	}
			///	else
			///	{
			///		throw new AdempiereException("Data not inserted in HR_Attendance For employee" +rs.getInt(1));
			///	}  //end added on 08-07-14
			}
			
		}
	/*	else
		{
			System.out.println("----------Attendance Processing----------");
			X_HR_Attendance HRAttendance = new X_HR_Attendance(getCtx(),0,null);
		
			HRAttendance.setAD_Org_ID(AD_Org_ID_ORG);
			HRAttendance.setIsActive(active);
			HRAttendance.setValue(value);
			HRAttendance.setHR_Period_ID(HR_Period_ID);
			HRAttendance.setHR_Employee_ID(HR_Employee_ID);
			HRAttendance.setProcessing(false);
			
			if(leavetype.equals("CLV")) {tCLV=tCLV.add(leave); HRAttendance.setCasualLeave(tCLV);}
			else if(leavetype.equals("ALV")) {tALV=tALV.add(leave); HRAttendance.setAnnualLeave(tALV);}
			else if(leavetype.equals("MAL")) {tMAL=tMAL.add(leave); HRAttendance.setMaternityLeave(tMAL);}
			else if(leavetype.equals("MLV")) {tMLV=tMLV.add(leave); HRAttendance.setMedicalLeave(tMLV);}
			else if(leavetype.equals("OLP")) {tOLP=tOLP.add(leave); HRAttendance.setOtherLeave1(tOLP);}
			else if(leavetype.equals("OLU")) {tOLU=tOLU.add(leave); HRAttendance.setOtherLeave2(tOLU);}
				
			Boolean is_Save=HRAttendance.save();
			if(is_Save==false)
				throw new AdempiereException("Data not inserted in HR_Attendance For employee" +rs.getInt(1));

			}*/
			if(tempDate==null || (tempDate.compareTo(minDate)!=0)){
			PreparedStatement sqld=DB.prepareStatement("delete from HR_HOSwSummery where minentry='"+minDate+"' and work_no='"+work_no+"' and dept is null and (late like '%LV%' or late like '%MAL%' or late like '%OL%')", get_TrxName());
			d=sqld.executeUpdate();
			sqld.close();
			tempDate=minDate;
			}
			Timestamp createddate=new Timestamp(System.currentTimeMillis());
			/*
			PreparedStatement sqlInsert = DB.prepareStatement("insert into HR_HOSwSummery
			(work_no,minentry,maxentry,late,remarks,created,updated,createdby,updatedby) 
			values('"+value+"','"+minDate+"','"+maxDate+"','"+leavetype+"','"+remark+"','"+createddate+"','"+createddate+"','"+login_user_ID+"','"+login_user_ID+"')", get_TrxName());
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

	@SuppressWarnings("deprecation")
	private void CheckDataCard() throws ParseException {
		// TODO Auto-generated method stub
		
		int count1=0;
		
		try {
			loadMySqlDriver();
			connectToDatabase();
			ResultSet rs=null;
			ResultSet rset1=null;
			PreparedStatement sql = null;
			PreparedStatement sql1;  //,sql2;
			String dt2 = null;
			Timestamp CheckedDate = null;
			Timestamp ExistDate = null;
	
			/* blocked by ayesha
			sql1 = con.prepareStatement("select DATEADD(s, Max(nDateTime), '1970-01-01 00:00:00') as date1,nEventIdn from TB_EVENT_LOG Group By nEventIdn "); //===== Added by shusmita on 26-08-15
				rset = sql1.executeQuery();
				while(rset.next())
				{
					CheckedDate = rset.getTimestamp(1);
					String node_no= rset.getString(2); //====== Added by shusmita on 26-08-15
				*/
					//========== Added by shusmita on 26-08-15 to bring data location and node wise
				///	sql2 = DB.prepareStatement("select max(dt_data) from HR_HOSwape where dept like '%DPTO%' and node_no="+node_no); //=== and node_no="+node_no is added by shusmita on 26-08-15
			
			/*
					sql2 = DB.prepareStatement("select max(dt_date) from HR_HOSwape where dept like '%DPTO%' and node_no="+node_no, get_TrxName()); //=== and node_no="+node_no is added by shusmita on 26-08-15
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
					
					if(ExistDate.compareTo(CheckedDate)==0)
					{
						System.out.println("no new data in data_card");
					}
					else
					{
					*/
						//=============by ayesha @12oct2023@
						SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
						String datemFrom = sdf.format(dateFrom);
						String datemTo = sdf.format(dateTo);
						String date3From = datemFrom.concat(" 00:00:00");
						String date4To = datemTo.concat(" 23:59:59");
						
						//=========delete data from HR_HOSwape table
						PreparedStatement stmt=null;
						String sqld="delete from HR_HOSwape "
								+ " where trunc(dt_date::date) between '"+date3From+"' and '"+date4To+"'  "
										+ " and dept='DPTO' ";					
						stmt=DB.prepareStatement(sqld,get_TrxName());
						stmt.executeUpdate();
						DB.close(stmt);
						stmt=null;
						//end
							
						Timestamp DTData = null;
						
						String NSql = null;
						
						NSql = "Select DATEADD(s, (nDateTime), '1970-01-01 00:00:00'),nUserID employeeID,nEventIdn deviceID from " 
								+ " TB_EVENT_LOG  "
								/*
								+ " Where DATEADD(s, (nDateTime), '1970-01-01 00:00:00') >= '"+ExistDate+"' "
								+ " and DATEADD(s, (nDateTime), '1970-01-01 00:00:00') <= '"+CheckedDate+"' " 
								+ " and nEventIdn = "+node_no+" ";
								*/
								+ " Where DATEADD(s, (nDateTime), '1970-01-01 00:00:00') >= '"+date3From+"' "
								+ " and DATEADD(s, (nDateTime), '1970-01-01 00:00:00') <= '"+date4To+"' " 
								+ " Union All "
								+" Select DATEADD(s, (nDateTime), '1970-01-01 00:00:00'),nUserID employeeID,nEventIdn deviceID from " 
								+ " TB_EVENT_LOG_BK  "
								+ " Where DATEADD(s, (nDateTime), '1970-01-01 00:00:00') >= '"+date3From+"' "
								+ " and DATEADD(s, (nDateTime), '1970-01-01 00:00:00') <= '"+date4To+"' " 
										+ " ";
						
						PreparedStatement pstmt1 = con.prepareStatement(NSql);		
						rs = pstmt1.executeQuery();
						
						/*sql = con.prepareStatement("Select FROM_UNIXTIME(timestamp),employeeID,deviceID from " 
								+ " Attendance_Record,Employee where employeeID=rfid "
								+ " where FROM_UNIXTIME(timestamp) >= '"+ExistDate+"' "
								+ " and FROM_UNIXTIME(timestamp) <= '"+CheckedDate+"' " 
								+ " and deviceID = "+node_no+" "
								+ " ");
						
					 
						rs = sql.executeQuery();*/
						
						while(rs.next())
						{
							String w_no = rs.getString(2);
						// add by shyamal 04-06-14: who are not exist in this DB their swap entry will skip to inset in this DB. 
							String p="select AD_Org_ID from hr_employee where value='"+w_no+"'";
							int orgId=DB.getSQLValue(get_TrxName(), p);
							if(orgId<=0) continue;
						//end shyamal	
							int DeviceID = rs.getInt(3);
							DTData = rs.getTimestamp(1);
							
							
							if(DTData!=null  && w_no != null)
							{
								//System.out.println(str);
	
								try{//priyanka@28sep

									sql=DB.prepareStatement("insert into HR_HOSwape(node_no,work_no,dt_date,dept) values('"+DeviceID+"','"+w_no+"','"+DTData+"','DPTO')", get_TrxName());
									//System.out.println(sql);
									sql.executeUpdate();
									count1++;
								}
								catch(Exception e)
								{
									System.out.println(e);
										
								}
									
								
								
							}
							
							sql.close();
						}
						pstmt1.close();
						rs.close();
						
					//}
						
				//}	
				
			//}
						
				
			//}
			
			//}
		
			//System.out.println(a1.size());
			
			
			System.out.println(count1 + " rows are inserted in HR_HOSwape table");
			con.close();
			//rset.close();
			rs.close();
			System.out.println("Successful");
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		
		}

	private boolean connectToDatabase() throws SQLException {
		// TODO Auto-generated method stub
		///String connectionUrl = "jdbc:mysql://172.31.10.25:3306/Attendance";
		///try {
		///	con = DriverManager.getConnection(connectionUrl,"attend", "d@nc3");
		String connectionUrl = "jdbc:sqlserver://172.31.10.26:1435;" + "databaseName=biostar;";
		try {
			con = DriverManager.getConnection(connectionUrl,"sa","sa123");
		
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
		// TODO Auto-generated method stub
		try {
			///Class.forName("com.mysql.jdbc.Driver");
			Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
			
			System.out.println(Level.INFO);
			log.log(Level.INFO, "Loaded driver OK");
			return true;
		} catch (Exception e) {
			
			log.log(
					Level.SEVERE,
					"Cannot load the driver, reason:"
							+ e.toString()
							+ "Probably the SQLServerDriver is not in the classpath");
			throw new SQLException(e.toString());
		}
	}
	 public static final String getDayName(final Timestamp minentry, final java.util.Locale locale)
     {
      SimpleDateFormat df=new SimpleDateFormat("EEEE",locale);
      return df.format(minentry);
     }
	 
	 /*//comment by shyamal on 20-07-14: It returns number of days of the month  	 
	 private BigDecimal getMonthDays(int HR_Period_ID) 
		{
			X_HR_Period period = new X_HR_Period(Env.getCtx(),HR_Period_ID,get_TrxName());	 	
			
			int days =0;
			int month = period.getStartDate().getMonth()+1;    
			int y = period.getStartDate().getYear();
			int year = 1900+y;					
			int date = 0;
			
			System.out.println("Paryoll Month : " +month);
			System.out.println("Payroll Year : " +year);
			
			 GregorianCalendar cal = new GregorianCalendar(Language.getLoginLanguage().getLocale());
		     cal.set(year, month, date);
		     days = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
		     BigDecimal TotalDays = new BigDecimal(days);
		     System.out.println("Total Days: " +days);
		     period = null;
			
			return TotalDays;
		}
	 */
	 
		/** added by shyamal on 20-07-14: This will returns number of days of defined HR_Period.
	 This is added b'cos of 15 days salary processing required 15 days attendance
	 */
	 private BigDecimal getMonthDays(int HR_Period_ID) 
		{
		     String sql = "SELECT EndDate-StartDate+1 FROM HR_Period WHERE HR_Period_ID = "+HR_Period_ID;
				return new BigDecimal(DB.getSQLValue(get_TrxName(), sql));
		}
	
	//Method added by shyamal on 08-07-14: 	 
	 private BigDecimal HolidayOnSaturday(Timestamp startdate,Timestamp enddate,int HR_Employee_ID,BigDecimal sday,BigDecimal esday, int AD_Org_ID)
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
	 			  "  and ("+AD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"+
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
	 			///}
	 		}
	 			///	Festival holiday on friday	
				
				String sqlFHF = " select count(day) as hday from"+
				   " (select 1 as a,name as hday,date1,to_char(date1, 'day') as day"+
				   " from c_nonbusinessday"+
				   " where (trunc(date1) between '"+startdate+"'  and '"+enddate+"')"+
				   "  and ("+AD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"+
				   " )as h where h.day like '%friday%'"+
				   " group by h.a";	
				
				int FHF=DB.getSQLValue(get_TrxName(), sqlFHF);
				if(FHF>0) FHS2=FHS2.add(new BigDecimal(FHF));
	 		///}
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
			   "  and ("+AD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"+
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
	 	pstmtBLV = DB.prepareStatement(BLVSql, get_TrxName());
	 	rsBLV = pstmtBLV.executeQuery();
	 	
	 	while(rsBLV.next())
	 	{
	 		Timestamp  d1= rsBLV.getTimestamp(1);
	 		Timestamp  d2= rsBLV.getTimestamp(2);
	 		
	 		String SqLvAndFH="select count(date1) as num from (select date1,to_char(date1, 'day') as day "
	 				+ " from c_nonbusinessday where date1 between '"+d1+"'  and '"+d2+"' and to_char(date1, 'day') not like '%saturday%'"
	 				+"  and ("+AD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"
	 						+ ") as p";
	 		LvAndFHCnt1=DB.getSQLValueBD(get_TrxName(), SqLvAndFH);
	 		LVAndFHCnt=LVAndFHCnt.add(LvAndFHCnt1);
	 		
	 		String SqlLvAndFHOnSaturday="select count(date1) as num from (select date1,to_char(date1, 'day') as day "
	 				+ " from c_nonbusinessday where date1 between '"+d1+"'  and '"+d2+"' and to_char(date1, 'day') like '%saturday%'"
	 				+"  and ("+AD_Org_ID+" =  any (select (regexp_split_to_table(OrgList, ',')) :: numeric)  or OrgList='0' )"
	 						+ " ) as p";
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
	 	
	 //ayesha@31oct2024@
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
}
