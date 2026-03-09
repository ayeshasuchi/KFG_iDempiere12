package org.eevolution.process;

import java.sql.Connection;
import java.sql.Date;
import java.sql.Driver;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.logging.Level;

import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.X_HR_HOSwSummery;
/**
 * GetAttendance(2nd process)
 * 
 * 
 * @author Priyanka@Sysnova.com
*/
public class GetAttendance extends SvrProcess {

	//@Override
	
	private static Connection con=null;
	static Connection conn=null;
	private static ResultSet rset=null;
	private static Driver driver=null;
	private final static String remoteIP = "172.16.253.111"; //"192.168.152.105";
	private final static String userName = "Personal";  //"Administrator";  
	private final static String password = "wub105";      // "password"    
	private final static String DNS = "RMS_A";
	//private static ArrayList<Integer> runList = new ArrayList<Integer>();
	
	static PreparedStatement sql1;
	
	protected void prepare() {
		// TODO Auto-generated method stub
		
	}

	@Override
	protected String doIt() throws Exception {
		// TODO Auto-generated method stub
		CheckDataCard();
		GetDataCard();
		String msg ="completed";
		return msg;
	}

	@SuppressWarnings("deprecation")
	private void GetDataCard() throws SQLException, ParseException {
		ResultSet rset=null;
		String sql;
		PreparedStatement sql1;
		ResultSet rt;
		//PreparedStatement sql2 = null;
		ResultSet rset1;
		ResultSet rset2=null;
		int count = 0;
		String Des = null,time11 = null;
		
		
			
			ResultSet rs=null;
			sql1 = DB.prepareStatement("select * from HR_HOSwape order by dt_date,card_no asc", get_TrxName()); //sort HR_HOSwape table
			rt = sql1.executeQuery();
			
			if(rt.next())
			{
			
			
			sql1 = DB.prepareStatement("select max(maxentry) from HR_HOSwSummery", get_TrxName());
			rset1= sql1.executeQuery();
			sql1 = DB.prepareStatement("select max(dt_date) from HR_HOSwape", get_TrxName());
			rset2 = sql1.executeQuery();
			
			if(rset1.next() && rset2.next())		//to stop repeated values in HR_HOSwSummery and run for new data
			{
				//java.util.Date mdate = rset1.getTimestamp(1);
				java.util.Date mdate = rset1.getDate(1);
				System.out.println(mdate);
				if(mdate==null)
				{
					java.text.DateFormat df = new SimpleDateFormat("yyyy-mm-dd");
					mdate = df.parse("2007-5-27");

				}
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				String datem = sdf.format(mdate);
				String date3 = datem.concat(" 01:01:01");
				String date4 = datem.concat(" 23:59:59");
				String sqld="delete from HR_HOSwSummery where minentry between '"+date3+"' and '"+date4+"'";
				PreparedStatement stmt=null;
				stmt=DB.prepareStatement(sqld, get_TrxName());
				stmt.executeUpdate();
				stmt.close();
			
			
			
			sql=("SELECT distinct to_date(CAST(EXTRACT(YEAR FROM dt_date) AS VARCHAR) ||'-'|| CAST(EXTRACT(MONTH FROM dt_date) AS VARCHAR) || '-' || CAST(EXTRACT(DAY FROM dt_date) AS VARCHAR),'YYYY-MM-dd') AS timestamp ,card_no FROM HR_HOSwape where dt_date >= '"+mdate+"';");
			PreparedStatement curgen = null;
			curgen = DB.prepareStatement(sql, get_TrxName());
			rset = curgen.executeQuery();
			while(rset.next())
			{
				System.out.println(rset.getDate(1));
				System.out.println(rset.getString(2));
				//String date = rset.getString(1);
				java.util.Date datee = rset.getDate(1);
				SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
                String date = sdf1.format(datee);
				String id = rset.getString(2);
				String date1 = date.concat(" 01:01:01");
				String date2 = date.concat(" 23:59:59");
				System.out.println(date1);
				System.out.println(date2);
				sql1 = DB.prepareStatement("select dc.card_no,min(dt_date),max(dt_date),dc.work_no "
											+	"from HR_HOSwape dc " 
											+	"where dc.dt_date between '"+date1+"' " 
											+	"and '"+date2+"'" 
											+	"and dc.card_no= '"+id+"' " 
											+	"group by dc.card_no,dc.work_no", get_TrxName());
				rs=sql1.executeQuery();
				while(rs.next())
				{
					System.out.println(rs.getString(1));
					System.out.println(rs.getString(2));
					System.out.println(rs.getString(3));
					String card_no = rs.getString(1);
					java.sql.Timestamp minentry = rs.getTimestamp(2);
					java.util.Date minen = rs.getDate(2);
					java.sql.Timestamp maxentry = rs.getTimestamp(3);
					String work_no = rs.getString(4);
					String name = getDayName(minentry,Locale.US);
					//String time = minentry.getHours() + "" +minentry.getMinutes();
					//SimpleDateFormat formatter = new SimpleDateFormat("HHmmss");
					//String dt2 = formatter.format(time);
					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HHmmss");
					String dt2 = formatter.format(minentry);
					
					StringTokenizer strt = new StringTokenizer(dt2, " ") ;
					while(strt.hasMoreTokens())
					{
						String date11 = strt.nextToken();
						time11 = strt.nextToken();
					
					}
					System.out.println(name);
					System.out.println(dt2);
					Integer j = Integer.parseInt(time11);
					if((name.compareTo("Saturday")!=0)&&(name.compareTo("Friday")!=0))
					{
						String time1 = "092000";
						Integer i = Integer.parseInt(time1);
						
						
						if (j > i)
						{
							Des = "Yes";
						
						}
						else
						{
							Des = "No";  
						}
						
						
					}
					else if(name.compareTo("Friday")==0)
					{
						Des = "No";
						
					}
					else if(name.compareTo("Saturday")==0)
					{
						String time2 = "140000";
						Integer k = Integer.parseInt(time2);
						
						if(j>k)
						{
							Des = "Yes";
							
						}
						else
						{
							Des = "No";
						}
					}
					
					/* blocked & added by ayesha @14Aug2024@
					sql2 = DB.prepareStatement("insert into HR_HOSwSummery(card_no,work_no,minentry,maxentry,late) values('"+card_no+"','"+work_no+"','"+minentry+"','"+maxentry+"','"+Des+"') ", get_TrxName());
					System.out.println("\nExecuting query: " +sql2);
					sql2.executeUpdate();
					*/
					
					X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(),0,get_TrxName());
                    hosw.setWorkNo(work_no);
                    hosw.setMinentry(minentry);
                    hosw.setMaxentry(maxentry);
                    hosw.setLate(Des);
                    hosw.setCardNo(card_no);
                    if(!hosw.save()) {
                    	 //IsCommit=false; 
                    }
					
					if(mdate.compareTo(minen)!=0)
					{
						count++;
					}
					
					
				}
				//sql2.close();
				sql1.close();
				//sql.close();
				
			}
			}
			
			
			System.out.println(count + " rows are inserted HR_HOSwSummery table");
			System.out.println("completed");
		
		}	
		
	}

	@SuppressWarnings("deprecation")
	private void CheckDataCard() throws ParseException {
		// TODO Auto-generated method stub
		
		int count1=0;
		
		try {
			loadJDBCDriver();
			connectToDatabase();
			ResultSet rs=null;
			PreparedStatement sql,sql1;
			
			
			sql1 = DB.prepareStatement("select max(dt_data) from HR_HOSwape", get_TrxName());
			rset = sql1.executeQuery();
			while(rset.next())
			{
				Timestamp dt1 = rset.getTimestamp(1);
				System.out.println(dt1);
				if(dt1== null)
				{
					String s = "2005-10-10 10:10:10";

					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					java.util.Date date = sdf.parse(s);
					java.sql.Timestamp dat1 = new java.sql.Timestamp(date.getTime());
					dt1 = dat1;
					
					 
				}
				SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				String dt2 = formatter.format(dt1);
				System.out.println(dt2);
				StringTokenizer strt1 = new StringTokenizer(dt2, " ") ;
				while(strt1.hasMoreTokens())
				{
					String dt3 = strt1.nextToken();
					System.out.println(dt3);
					String result = dt3.replace("-", "");
					System.out.println(result);
					String time1 = strt1.nextToken();
					String result1 = time1.replace(":", "");
					System.out.println(result1);
					String result2 = result.concat(";");
					String date3 = result2.concat(result1);
					System.out.println(date3);
					
					
					
					sql1 = con.prepareStatement("select max(dt_data) from data_card");
					rset = sql1.executeQuery();
					while(rset.next())
					{
						String result4 = rset.getString(1);
						StringTokenizer strt2 = new StringTokenizer(result4, ";") ;
						while(strt2.hasMoreTokens())
						{
							String Date2 = strt2.nextToken();
							String Time1 = strt2.nextToken();
							String Time2 = Time1.substring(0, 6);
							String Date3 = Date2.concat(";");
							String date5 = Date3.concat(Time2);
							System.out.println(date5);
							
							
						if(date3.compareTo(date5)==0)
						{
							System.out.println("no new data in data_card");
						}
						else
						{
							
							sql = con.prepareStatement("select node_no,work_no,d_card,t_card,card_no,io,w_card,dt_data,id_mins from data_card "
									+ "where dt_data >= '"+date3+"' "
									+ "and dt_data <= '"+date5+"' " 
									+  "order by dt_data,t_card,d_card");
							
						 
							rs = sql.executeQuery();
							
							while(rs.next())
							{
								String d_card = rs.getString(3);
								String t_card = rs.getString(4);
								String str = rs.getString(8);
								if(d_card!=null && str!=null && t_card != null)
								{
									//System.out.println(str);
									StringTokenizer strt = new StringTokenizer(str, ";") ;
									while(strt.hasMoreTokens() && t_card != null && d_card!=null )
									{
										
										String Date1 = strt.nextToken();
										System.out.println(Date1);
										int Year = Integer.parseInt(Date1.substring(0, 4));
										int month = Integer.parseInt(Date1.substring(4, 6));
										int day = Integer.parseInt(Date1.substring(6, 8));
										System.out.println(Year);
										System.out.println(month);
										System.out.println(day);
										
										String Time = strt.nextToken();
										System.out.println(Time);
										int hour = Integer.parseInt(Time.substring(0, 2));
										int min = Integer.parseInt(Time.substring(2, 4));
										int sec = Integer.parseInt(Time.substring(4, 6));
										System.out.println(hour);
										System.out.println(min);
										System.out.println(sec);
										String Date = Year + "-" + month + "-" + day;
										String time = hour + ":" + min + ":" + sec;
										
										
										
										int hour1 = Integer.parseInt(t_card.substring(0, 2));
										int min1 = Integer.parseInt(t_card.substring(2, 4));
										int sec1 = Integer.parseInt(t_card.substring(4, 6));
										
										int Year1 = Integer.parseInt(d_card.substring(0, 4));
										int month1 = Integer.parseInt(d_card.substring(4, 6));
										int day1 = Integer.parseInt(d_card.substring(6, 8));
										
										String dt_Date = Year1 + "-" + month1 + "-" + day1;
										String dt_time = hour1 + ":" + min1 + ":" + sec1;
										
										
										
										
										
										sql=DB.prepareStatement("insert into HR_HOSwape(node_no,work_no,d_card,t_card,card_no,io,w_card,dt_data,dt_date,id_mins) values('"+rs.getInt(1)+"','"+rs.getString(2)+"','"+rs.getString(3)+"','"+rs.getString(4)+"','"+rs.getString(5)+"','"+rs.getString(6)+"','"+rs.getString(7)+"','"+Date+ " " +time+"','"+dt_Date+ " " +dt_time+"','"+rs.getString(9)+"')", get_TrxName());
										sql.executeUpdate();
										count1++;
										
									}
									
								}
								
								sql.close();
							}
							
						}
							
					}	
					
				}
						
				
			}
			
			}
		
			//System.out.println(a1.size());
			
			
			System.out.println(count1 + " rows are inserted in HR_HOSwape table");
			con.close();
			System.out.println("Successful");
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		
		}

	private boolean connectToDatabase() throws SQLException {
		// TODO Auto-generated method stub
		String connectStr = "jdbc:JDataConnect://" + remoteIP + ":1150/" + DNS
				+ ":" + userName + ":" + password;
		try {
			con = driver.connect(connectStr, new Properties());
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

	private boolean loadJDBCDriver() throws SQLException {
		// TODO Auto-generated method stub
		try {
			driver = (Driver) Class.forName("JData4_0.sql.$Driver")
					.newInstance();
			//driver = (Driver) Class.forName("org.postgresql.Driver")
			//		.newInstance();
			System.out.println(Level.INFO);
			System.out.println("connected");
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
		
	}
	

