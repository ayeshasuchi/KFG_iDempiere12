package org.compiere.process;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;


import org.compiere.model.MRun;
import org.compiere.model.MRunIngredient;
import org.compiere.model.PO;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
  
//##################### Start: T20 ##################
/* code blocked for unused packages.

import com.NetDirect.Jdbc.*;
import org.compiere.util.Language;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import java.text.DateFormat;
import java.sql.ResultSetMetaData;
*/
//##################### End: T20 ####################
/** 
 *  GetRepeteDataSQL
 *
 *  @author     Masud @ Sysnova
 *  @version    $Id: GetRepeteDataSQL.java,v 1.0 2012/01/19 02:00:44 Extreme Exp $
 *  @updated	2012-02-16  
 *  @updated	2012-03-02          
 *  
 */     

public class GetRepeteDataSQL extends SvrProcess 
{ 

	private Connection con;
	private Driver driver;
	private final String remoteIP = "192.168.151.111"; //"192.168.151.111";
	private final String userName = "sysnova";  //"sysnova";  
	private final String password = "mkhan";      // "mkhan"    
	private final String DNS = "RunBatchSQL";
	private int latestRun;
	private String sql;
	Statement s;
	ResultSet rs;
	private ArrayList<Integer> runList = new ArrayList<Integer>(); 
	private Vector<Integer> runV = new Vector<Integer>();

	private boolean boolParam;
	private Date dateParam;
	private String rangeFrom;
	private String rangeTo;
	private int intParam;
	private BigDecimal bigDecParam;
	private PO record;
    private String msg;
	/** Logger */
	private static CLogger s_log = CLogger.getCLogger(GetRepeteDataSQL.class); 

	// private ArrayList<Integer>

	/**
	 * The prepare function is called first and is used to load parameters which
	 * are passed to the process by the framework. Parameters to be passed are
	 * configured in Report & Process -> Parameter.
	 * 
	 */
	@Override
	protected void prepare() {

		// Each Report & Process parameter name is set by the field DB Column
		// Name
		for (ProcessInfoParameter para : getParameter()) {
			if (para.getParameter() == null)
				;
		}
		try {
			connectURL();  //===added by Shusmita on 17-10-16
			//loadJDBCDriver(); //===blocked by Shusmita on 17-10-16
			//connectToDatabase();  //===blocked by Shusmita on 17-10-16
			// populateTable();
			// displayTable();
			// con.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		// you can also retrieve the id of the current record for processes
		// called from a window
		int recordId = getRecord_ID();  
	}
	
	private void connectURL() throws SQLException{

		// Create a variable for the connection string.
	     String connectionUrl = "jdbc:sqlserver://192.168.151.111:1433;" + "databaseName=master;";

	      try {
	         // Establish the connection.
	         Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
	         System.out.println("Driver okay");
	         con = DriverManager.getConnection(connectionUrl,"sa","123");//user,password 
	         System.out.println("Connection Made");
	      }
	      // Handle any errors that may have occurred.
	      catch (Exception e) {
	         e.printStackTrace();
	      }
	      finally {
	         if (rs != null) try { rs.close(); } catch(Exception e) {}
	      }

	
		
	}

	private boolean connectToDatabase() throws SQLException {
		String connectStr = "jdbc:JDataConnect://" + remoteIP + ":1150/" + DNS
				+ ":" + userName + ":" + password;

		s_log.log(Level.INFO, "Starting connection to " + connectStr);
		try {
			con = driver.connect(connectStr, new Properties());
			System.out.println(con);
			s_log.log(Level.INFO, "Connected to database OK");
			return true;
		} catch (SQLException e) {
			s_log.log(Level.SEVERE,
					"Cannot connect to database, reason:" + e.toString());
			throw e;
		}

	}

	private boolean loadJDBCDriver() throws SQLException {
		try {
			driver = (Driver) Class.forName("JData4_0.sql.$Driver")
					.newInstance();
			s_log.log(Level.INFO, "Loaded driver OK");
			return true;
		} catch (Exception e) {
			s_log.log(
					Level.SEVERE,
					"Cannot load the driver, reason:"
							+ e.toString()
							+ "Probably the JData4_0.jar is not in the classpath");
			throw new SQLException(e.toString());
		}
	}

	/**
	 * The doIt method is where your process does its work
	 */
	@Override
	protected String doIt() throws Exception {  

		if(con == null){ 
			return "Unable to conncet with "+remoteIP;
		}		
		
		 //=====Added by Shusmita to run some sql sript before query on 22-10-16 ===============
		 
		 Statement scrip_stmt = con.createStatement(); 
		 /****** Object:  LinkedServer [RUNBATCHSQL]    Script Date: 10/20/2016 16:09:40 ******/
		 String script = "IF  EXISTS (SELECT srv.name FROM sys.servers srv WHERE srv.server_id != 0 AND srv.name = N'RUNBATCHSQL')EXEC master.dbo.sp_dropserver @server=N'RUNBATCHSQL', @droplogins='droplogins'"
			 /****** Object:  LinkedServer [RUNBATCHSQL]    Script Date: 10/20/2016 16:09:40 ******/
			 +" EXEC master.dbo.sp_addlinkedserver @server = N'RUNBATCHSQL', @srvproduct=N'MS Access', @provider=N'MSDASQL', @datasrc=N'RUNBATCHSQL', @location=N'DSN'" 
			 /* For security reasons the linked server remote logins password is changed with ######## */
			 +" EXEC master.dbo.sp_addlinkedsrvlogin @rmtsrvname=N'RUNBATCHSQL',@useself=N'False',@locallogin=NULL,@rmtuser=N'sysnova',@rmtpassword='123' "  
			 +" EXEC master.dbo.sp_addlinkedsrvlogin @rmtsrvname=N'RUNBATCHSQL',@useself=N'False',@locallogin=N'sa',@rmtuser=N'sysnova',@rmtpassword='123' " 
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'collation compatible', @optvalue=N'false'" 
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'data access', @optvalue=N'true'" 
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'dist', @optvalue=N'false'"
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'pub', @optvalue=N'false' "
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'rpc', @optvalue=N'false' "
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'rpc out', @optvalue=N'false' "
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'sub', @optvalue=N'false' "
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'connect timeout', @optvalue=N'0' "
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'collation name', @optvalue=null "
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'lazy schema validation', @optvalue=N'false' "
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'query timeout', @optvalue=N'0' "
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'use remote collation', @optvalue=N'true' "
			 +" EXEC master.dbo.sp_serveroption @server=N'RUNBATCHSQL', @optname=N'remote proc transaction promotion', @optvalue=N'true' " ;  

		 boolean a=scrip_stmt.execute(script);
		 scrip_stmt.close();
		 scrip_stmt=null;
		 
		//=====End by Shusmita
		
		 latestRun = getLatestRun(); 
		 //nRunID<>40412 and nRunID>54448  nSerial>76637  // extra 190 Added with nSerial on 13-07-2014 by Shusmita 
		 s = con.createStatement();      
		 sql = "select * from openquery(RUNBATCHSQL, 'SELECT nSerial FROM Run where (nSerial+190) > "+latestRun+"  and nSerial>76637  and binprogress=0 and bcanceled=0 order by nSerial')";   
		 rs = s.executeQuery(sql);       
		 while(rs.next()) 
		 {
			 runList.add(rs.getInt(1));  
			 runV.add(rs.getInt(1));  
		 }
		 s.close(); 
		 s=null;
		 rs=null;
		 msg = "Total saved: = "+runList.size();   
		 int t_runID = 0;
		 int t_prodProduct = 0;
		 String repeteProductID = "";
		 String repeteConsumeID = "";
		 Timestamp t_movemetdate = null;
		 String t_movemetdate1 = null;
		 BigDecimal t_prodQty = Env.ZERO;
		 boolean isRunCreated=false;
		 boolean isSave_Line=false;
		 int lineCount = 10;
		 String t_Shift = "";
		 
		 int t_consumeProduct = 0;
		 BigDecimal t_consumeQty = Env.ZERO;
		 MRun run = null;
		 //runList.clear();runList.add(40410);   
		 Boolean isCommit=true;

		 s = con.createStatement();    
		 destroy:
		 for(Integer ID : runList) 
		 {
			 boolean isParent = false; 
			 sql =   
				 " select * from openquery(RUNBATCHSQL, 'SELECT r.nSerial,r.strIDCode as rstrIDCode,r.fTons,CDate(r.dEndTime),b.strIDCode as bstrIDCode,round(sum(b.fActAmount),15) " +
				 " FROM Run r " +
				 " INNER JOIN BatchIngredient b ON (r.nRunID = b.nRunID) " +
				 " WHERE r.nSerial = " +ID+ 
				 " GROUP BY r.nSerial,r.strIDCode,r.fTons,r.dEndTime,b.strIDCode  "+
				 "')";
			 ResultSet rs = s.executeQuery(sql);   
			 int countRsData=0;
			 while(rs.next())
			 {
				//Data Filter
				 if(!isRunCreated)
				 {
					 t_runID = rs.getInt(1)+190;   // extra 190 Added with nSerial on 13-07-2014 by Shusmita
					 t_prodProduct = getProductID(new StringTokenizer(rs.getString(2), "/").nextToken().toString());
					 t_prodQty = rs.getBigDecimal(3,3);	
					 //Date dt = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss.SSS").parse(rs.getString(4));
					 
					 StringTokenizer token = new StringTokenizer(rs.getString(4));
					 String date = token.nextToken();
					 String time = token.nextToken();
					 int hour = Integer.parseInt(time.substring(0, 2));
					 int minute = Integer.parseInt(time.substring(3, 5));
					 Date move = new SimpleDateFormat("yyyy-MM-dd").parse(date);	

 					 t_Shift = shiftCalc(hour , minute);
 					 if(hour>=0 && hour<=5)
 					 {
 						t_movemetdate = getYesterday(new Timestamp(move.getTime()), 1); 
 					 }
 					 else {  
 					 t_movemetdate = new Timestamp(move.getTime());	  
 					 } 					 
				 }   
				 t_consumeProduct = getProductID(new StringTokenizer(rs.getString(5), "/").nextToken().toString());  
				 repeteProductID = rs.getString(2); 
				 repeteConsumeID = rs.getString(5); 
				 t_consumeQty = rs.getBigDecimal(6, 15);          
				   
				 try
				 { 				 
				// Object Saving Start.. 
				 if(!isRunCreated)   
					{     
					isParent = true; 
					run = new MRun(getCtx(), 0 , get_TrxName());      
					run.setM_Product_ID(t_prodProduct);
					run.setMovementDate(t_movemetdate); 
					run.setDescription("Repeat Production:");
					run.setProductionQty(t_prodQty);
					run.setValue(t_runID+"");
					run.setShift(t_Shift);
					run.setAD_Org_ID(1000049);
					run.setType("B"); //==Added by shusmita on 03-01-2019

						boolean isSave=run.save();
						if(!isSave){
							System.out.println("RUN:"+t_runID+" not saved");
							break;
						}
						else {					
							isRunCreated=true;  
						}   	
					}   
				MRunIngredient mRunIngredient=null;     
				if(isRunCreated && t_consumeQty.compareTo(Env.ZERO)==1)     
				{
					isParent = false;
					mRunIngredient = new MRunIngredient(run);
					mRunIngredient.setDescription("Repeat Production Line: ");
					mRunIngredient.setM_Product_ID(t_consumeProduct);
					mRunIngredient.setMovementQty(t_consumeQty);
					mRunIngredient.setLine(lineCount);
					mRunIngredient.setAD_Org_ID(1000049); 
					 
					isSave_Line=mRunIngredient.save();
					if(!isSave_Line)
					{
						System.out.println("Line of RUN:"+t_runID+" not saved");
						break ;
					}
					else
						lineCount+=10;    
				 }
			   }catch(Exception ee) 
			   { 
				   String product = "";
				   if(isParent)
					   product = repeteProductID;
				   else product = repeteConsumeID;
					   
				   System.out.println("RUN ID ="+t_runID +"Product = "+product);       
				   msg = "Product :"+product+" is not available for RUN :"+t_runID+" in ERP System!";
				   ee.printStackTrace();				   
				   this.rollback();
				   break destroy;    
			   }
			   countRsData++;

			 }
			 
			// Added by Shusmita to commit the data after each scheduler ID 
			 if(isRunCreated && isCommit != false){
				 this.commit();
			 }
			 else{
				 if(countRsData > 0){
				   msg = " Rolled Back for ID :"+ID;
				   System.out.println(" Rolled Back for ID :"+ID);       
				   this.rollback();
				   break destroy;  
				 }
			 }
			 
			 //Reset for new RUN
			 isRunCreated = false; 
			 run = null;
			 lineCount = 10;
		 } // End processing - of 1 RUN ID

		 		
		con.close(); 
		con = null; 
		runList.clear();
		runList = null; 
		
		return msg; 
	}

	private String shiftCalc(int h, int m)  
	{ 
		
		if(h >= 6 && h <14)
		{
			if (h == 14)
			{
				if(m > 0)
					return "B";
			}
			return "A";
		}
			
		else if(h>=14 && h<= 22)
		{
			if (h==22)
			{
				if(m > 0)
					return "C"; 
			}
			return "B";
		}
			 
		else
			return "C";
			
	}

	private Timestamp getYesterday(Timestamp from, int day) {
		
		 Calendar cal = Calendar.getInstance();
		 cal.setTimeInMillis(from.getTime());
		 cal.add (Calendar.DATE, -day);		 
		 return new Timestamp(cal.getTime().getTime()); 
		
	}
	
	private int getProductID(String Value){
	    return DB.getSQLValue(get_TrxName(), "SELECT M_Product_ID FROM M_Product WHERE value= '"+Value+"' ");
		
	}

	private int getLatestRun() { 
		String sql = "SELECT max(cast(value as int)) FROM T_Run where ad_org_id=1000049 and type = 'B'";
		return DB.getSQLValue(get_TrxName(), sql);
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

}
