package org.compiere.process;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.DateFormat;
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

  
/*
 * by ayesha @19Sep2023@ 
 *  allow wrong product code entry  
 */

public class GetGojariaBroilerData extends SvrProcess 
{ 

	private Connection con;
	private Driver driver;
	private final String remoteIP = "192.168.151.86"; //"192.168.151.111";
	private final String userName = "sysnova";  //"sysnova";  
	private final String password = "mkhan";      // "mkhan"    
	private final String DNS = "RunBatchSQL";
	private String latestRun;
	private String sql;
	private StringBuffer sql1;
	Statement s;
	ResultSet rs_u;
	private ArrayList<String> runList = new ArrayList<String>(); 
	private Vector<String> runV = new Vector<String>();

	private boolean boolParam;
	private Date dateParam;
	private String rangeFrom;
	private String rangeTo;
	private int intParam;
	private BigDecimal bigDecParam;
	private PO record;
    private String msg;
    int T_Run_ID=0;
	/** Logger */
	private static CLogger s_log = CLogger.getCLogger(GetGojariaLayerData.class); 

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
			connectURL();
			//connectToDatabase();
			// populateTable();
			// displayTable();
			// con.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		// you can also retrieve the id of the current record for processes
		// called from a window
		//int recordId = getRecord_ID();  
	}

	private void connectURL() throws SQLException
	{

		// Create a variable for the connection string.
	     String connectionUrl = "jdbc:sqlserver://192.168.151.86:1433;" + "databaseName=VSCADA_2.2;";

	      try {
	         // Establish the connection.
	         Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
	         System.out.println("Driver okay");
	         con = DriverManager.getConnection(connectionUrl,"sa","sa123");//user,password 
	         System.out.println("Connection Made");
	      }
	      // Handle any errors that may have occurred.
	      catch (Exception e) {
	         e.printStackTrace();
	      }
	      finally {
	         if (rs_u != null) try { rs_u.close(); } catch(Exception e) {}
	      }

	
		
	}

	
	

	/**
	 * The doIt method is where your process does its work
	 */
	@Override
	
	protected String doIt() throws Exception 
	{  
		
		 int count=0;
		 int no=0;
		 runList.clear();
		 String s1="";
		 String s2="";
		 T_Run_ID=0;
		if(con == null){ 
			return "Unable to conncet with "+remoteIP;
		}		
		 latestRun = getLatestRun(); 
		 //nRunI<>40412 and nRunID>54448  nSerial>76637  
		 if (latestRun == null || latestRun.equals(""))
		 {
			 latestRun = "1";
			 no=Integer.parseInt(latestRun);
		 }
		 else
		 {
			 StringTokenizer t1=new StringTokenizer(latestRun,".");
			 while(t1.hasMoreTokens()) 
			 {
				 s1=t1.nextToken();
				 s2=t1.nextToken();
			 }

			// count = getLatestRunCount(latestRun);   	//blocked by Shusmita on 11-02-14
			// s1 = latestRun;
			 no=Integer.parseInt(s1);
			 count=Integer.parseInt(s2);

		 }
		 
			 
			 //int count=Integer.parseInt(s2);
		 
		 s = con.createStatement(); 
		

		 
		
		 sql = " ( SELECT finish.scheduleId FROM [VSCADA_2.2].dbo.FinishedBatch  as finish "
			 + " WHERE finish.scheduleId = "+no
			 + " AND finish.status in( " +"'Mixing Complete')" +""
			 + " AND finish.batchno > " + count + " GROUP BY finish.scheduleId )"
			 + " union all " 
			 + " ( SELECT finish.scheduleId FROM [VSCADA_2.2].dbo.FinishedBatch  as finish "
			 + " WHERE finish.scheduleId > "+no
			 + " AND finish.status in( " +"'Mixing Complete')" +""
			 + " GROUP BY finish.scheduleId )"
			 + " ORDER BY finish.scheduleId";
		 
		 rs_u = s.executeQuery(sql);       
		 while(rs_u.next()) 
		 {
			 runList.add(rs_u.getString(1));  
			
		 }
		 s.close(); 
		 s=null;
		 rs_u=null;
		 msg = "Total saved: = "+runList.size();   
		 String t_runID = "";
		 int t_prodProduct = 0;
		 String repeteProductID = "";
		 String repeteConsumeID = "";
		 Timestamp t_movemetdate = null;
		 String t_movemetdate1 = null;
		 BigDecimal t_prodQty = Env.ZERO;
		 BigDecimal t_qnty= Env.ZERO;
		 boolean isRunCreated=false;
		 boolean isSave_Line=false;
		 int lineCount = 10;
		 String t_Shift = "";
		 
		 int t_consumeProduct = 0;
		 //by ayesha @19Sep2023@
		 String pcode = ""; 
		 String ccode = ""; 
		 //end
		 BigDecimal t_consumeQty = Env.ZERO;
		 MRun run = null;
		 //runList.clear();runList.add(40410);
		 s = con.createStatement();  
		 //runList.clear();
		 //runList.add("1000097");
		 //runList.add("1000098");
		 destroy:
		 for(String ID : runList) 
		 {
			 boolean isParent = false; 
			 Boolean isCommit=true; //====added on 13-11-2016 by shusmita

			 
			 
			 sql =   
					 " select FinishedBatch.scheduleId,FinishedBatch.recipeid,round(SUM([Dosing Report].actQty),15) actqty " +
					 " ,max(FinishedBatch .dateTime) datetime,Material.[Material Code]"+ 
					 "  ,max(FinishedBatch.batchId) batchId" +
					 " FROM [VSCADA_2.2].dbo.[Dosing Report] " +
					 " INNER JOIN [VSCADA_2.2].dbo.Material on Material .[Material Id]=[Dosing Report] .materialId"+
					 " inner join [VSCADA_2.2].dbo.FinishedBatch on [Dosing Report] .batchId =FinishedBatch.batchId  " +
					 " where FinishedBatch.batchId >  " +latestRun+ 
					 " and FinishedBatch.scheduleId = " +ID+
					 " and status in( "+ "'Mixing Complete')"+ "" +
					 " GROUP BY FinishedBatch.scheduleId,FinishedBatch.recipeid,Material.[Material Code] "+
					 " ";
			 
			
			 ResultSet rs = s.executeQuery(sql);
			 int countRsData=0;
			 
			 while(rs.next())
			 {
				 
				 //by ayesha @19Sep2023
				 pcode = ""; 
				 ccode = ""; 
				 //end
				 
				//Data Filter
				 if(!isRunCreated)
				 {
					 t_runID = rs.getString(6);  
					 if (rs.getString(2).contains("/")) {
						 t_prodProduct = getProductID(new StringTokenizer(rs.getString(2), "/").nextToken().toString());
						 pcode=  new StringTokenizer(rs.getString(2), "/").nextToken().toString();
					 }
					 else {
						 t_prodProduct = getProductID(rs.getString(2));
						 pcode=  rs.getString(2);
					 }
					 //t_prodQty = rs.getBigDecimal(3,3);	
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
				 
				 ccode = ""; 
				 
				 if (rs.getString(5).contains("/")) {
					 t_consumeProduct = getProductID(new StringTokenizer(rs.getString(5), "/").nextToken().toString());
					 ccode = new StringTokenizer(rs.getString(5), "/").nextToken().toString(); 
				 }
				 else {
					 t_consumeProduct = getProductID(rs.getString(5));
					 ccode = rs.getString(5);
				 }
				 repeteProductID = rs.getString(2); 
				 
				 repeteConsumeID = rs.getString(5); 
				 
				 
				 t_consumeQty = rs.getBigDecimal(3, 15);         
				   
				 try
				 { 				 
				// Object Saving Start.. 
				 if(!isRunCreated)   
					{ 
					t_prodQty = Env.ZERO;
					
					t_prodQty = getProducedQty(ID);
					
					if(t_prodQty.compareTo(Env.ZERO)==1)
					{
						t_prodQty = t_prodQty.divide(new BigDecimal(1000), 10, BigDecimal.ROUND_HALF_UP);
					}
					
					isParent = true; 
					run = new MRun(getCtx(), 0 , get_TrxName());      
					run.setM_Product_ID(t_prodProduct);
					run.setMovementDate(t_movemetdate); 
					run.setDescription("PLC Repeat Production:");
					run.setProductionQty(t_prodQty);
					run.setValue(t_runID+"");
					run.setShift(t_Shift);
					run.setAD_Org_ID(1000049);
					run.setType("B"); //==Added by shusmita on 03-01-2019
					
					run.setpcode(pcode); //added by ayesha @19sept2023@
					
						boolean isSave=run.save();
						if(!isSave){
							isCommit=false; //====added on 13-11-2016 by shusmita
							System.out.println("RUN:"+t_runID+" not saved");
							break;
						}
						else {					
							isRunCreated=true;  
							System.out.println("RUN:"+t_runID+"  saved");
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
					
					mRunIngredient.setpcode(ccode); //added by ayesha @19sept2023@
					 
					isSave_Line=mRunIngredient.save();
					if(!isSave_Line)
					{
						System.out.println("Line of RUN:"+t_runID+" not saved");
						break ;
					}
					else
					{
						lineCount+=10;  
						//System.out.println("t_consumeQty " + t_consumeQty);
						//t_prodQty = t_prodQty.add(t_consumeQty);
						//System.out.println("Total" + t_prodQty);
					}
				 }
				/*
				if(t_prodQty.compareTo(Env.ZERO) ==1)
				{
					run.setProductionQty(t_prodQty);
					boolean isSave=run.save();
					if(!isSave)
					{
						System.out.println("RUN:"+t_runID+" not updated");
						break;
					}
				}
				*/
			   }catch(Exception ee) 
			   { 
				   isCommit=false; //====added on 13-11-2016 by shusmita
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
				   msg = " Rolled Back for Scheduler ID :"+ID;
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
		
		if(h >= 6 && h <=14) //Fixed at 24-Mar-2012 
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

		return DB.getSQLValue(get_TrxName(), "SELECT M_Product_ID FROM M_Product WHERE upper(value)= upper('"+Value+"') ");
		
	}

	private String getLatestRun() { 
		//String sql = "SELECT max(value) FROM T_Run where ad_org_id=1000049";
		String sql = "select  value,t_run_id from t_run " +
					"where t_run_id = (select max(t_run_id) from t_run where ad_org_id = 1000049 and type = 'B' and isactive = 'Y' and movementdate > '2019-06-01') ";
		String s="";
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				//s=new StringTokenizer(rs.getString(1), "/").nextToken().toString();
				s=rs.getString(1);
				T_Run_ID=rs.getInt(2);
				/*if(s != null)
				{
					s=new StringTokenizer(rs.getString(1), "/").nextToken().toString();
				}*/
			}
			
		rs.close();
		pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return s;
		//return DB.getSQLValue(get_TrxName(), sql);
	}
	
	private BigDecimal getProducedQty(String scheduleId) 
	{
		BigDecimal producedQty = Env.ZERO;
		
		String sql1 =   
				 " select sum([Dosing Report].setQty) as SetQty " +
				 " FROM  [VSCADA_2.2].dbo.[Dosing Report] "+ 
				 " inner join [VSCADA_2.2].dbo.FinishedBatch on [Dosing Report] .batchId =FinishedBatch.batchId "+
				 " where FinishedBatch.scheduleId =  " +scheduleId+ 
				 " AND FinishedBatch.batchId >  " +latestRun+ 
				 " AND FinishedBatch.status in( "+ "'Mixing Complete')"+ "" +
				 " ";
		 
		
		 try {
			 //PreparedStatement pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
			 Statement NewS1 = con.createStatement();  
			 ResultSet rs1 = NewS1.executeQuery(sql1);
			 if(rs1.next())
			 {
				if(rs1.getBigDecimal(1) != null)
					producedQty = rs1.getBigDecimal(1);
			 }
			 rs1.close();
			 NewS1.close(); 
			 NewS1=null;
			 //pstmt1.close();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		
		return producedQty;
	}
	
	
	//Added by Shusmita for getting max count no from t_run value
	
	private int getLatestRunCount(String sn) { 
		//String sql = "select max(cast(split_part(value,'/','2') as INT)) from t_run where ad_org_id=1000049 and split_part(value,'/','1')= '"+sn+"' ";
		String sql = "select max(cast(split_part(value,'/','2') as INT)) from t_run where T_Run_ID="+T_Run_ID;
		String s="";
		int a=0;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{				
				a=rs.getInt(1);
			}
			
		rs.close();
		pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return a;		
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
