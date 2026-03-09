package org.compiere.process;

import java.math.BigDecimal;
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

  
     

public class GetSalandarData extends SvrProcess 
{ 

	private Connection con;
	private Driver driver;
	private final String remoteIP = "192.168.146.240"; //"192.168.151.111";
	private final String userName = "sysnova";  //"sysnova";  
	private final String password = "mkhan";      // "mkhan"    
	private final String DNS = "RunBatch";
	private String latestRun;
	private String sql;
	private StringBuffer sql1;
	Statement s;
	ResultSet rs;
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
	private static CLogger s_log = CLogger.getCLogger(GetRepeteData.class); 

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

	private void connectURL() throws SQLException{
		// TODO Auto-generated method stub

		// TODO Auto-generated method stub
		// Create a variable for the connection string.
	     String connectionUrl = "jdbc:sqlserver://192.168.146.240:1433;" + "databaseName=VSCADA1.1;";
	     // String connectionUrl = "jdbc:sqlserver://192.168.152.5:1433;" + "databaseName=VSCADA1.1;";

	      try {
	         // Establish the connection.
	         Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
	         con = DriverManager.getConnection(connectionUrl,"sa","sa123");//user,password
	         //con = DriverManager.getConnection(connectionUrl,"sa","sa");//user,password
	         System.out.println("Connection Made");
	      }

	      // Handle any errors that may have occurred.
	      catch (Exception e) {
	         e.printStackTrace();
	      }
	      finally {
	         if (rs != null) try { rs.close(); } catch(Exception e) {}
	         //if (stmt != null) try { stmt.close(); } catch(Exception e) {}
	         //if (con != null) try { con.close(); } catch(Exception e) {}
	      }

	
		
	}

	
	

	/**
	 * The doIt method is where your process does its work
	 */
	@Override
	
	protected String doIt() throws Exception {  
		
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
		 if (latestRun == null)
		 {
			 latestRun = "1";
			 no=Integer.parseInt(latestRun);
		 }
		 else
		 {
			 StringTokenizer t1=new StringTokenizer(latestRun,"/");
			 while(t1.hasMoreTokens()) 
			 {
				 s1=t1.nextToken();
				 s2=t1.nextToken();
			 }

			// count = getLatestRunCount(latestRun);   	//blocked by Shusmita on 11-02-14

			 no=Integer.parseInt(s1);
			 count=Integer.parseInt(s2);

		 }
		 
			 
			 //int count=Integer.parseInt(s2);
		 
		 s = con.createStatement(); 
		 String FinishRecipe = "\"Finish Recipe\"";
		 String schedulerID = "\"scheduler ID\"";
		 String schedulerNo = "\"scheduler No\"";
		 String materialCode = "\"Material Code\"";
		 String actualQty = "\"Actual Quantity\"";
		 String prodctnQty = "\"Total Actual Quantity\"";
		 String stopDate = "\"Stop Date\"";
		 String stopTime = "\"Stop Time\"";
		 String recipeID = "\"Recipe ID\"";
		 String schedulerCount = "\"Scheduler Count\"";
		 
		//sql = "SELECT distinct "+schedulerID+","+schedulerCount+","+schedulerNo+" FROM "+FinishRecipe+" where "+schedulerNo+" = 5343 and "+schedulerCount+ " > 0 order by "+schedulerNo+","+schedulerCount+"";  		

		 // Changed by Shusmita on 22-09-13
		 
		 sql = "(SELECT distinct "+schedulerID+","+schedulerCount+","+schedulerNo+" FROM "+FinishRecipe+" where "+schedulerNo+" = "+no+" and "+schedulerCount+ " > "+count+")"+		
		       " union all (SELECT distinct "+schedulerID+","+schedulerCount+","+schedulerNo+" FROM "+FinishRecipe+" where "+schedulerNo+" > "+no+") order by "+schedulerNo+","+schedulerCount+"";  		

		 
		 rs = s.executeQuery(sql);       
		 while(rs.next()) 
		 {
			 runList.add(rs.getString(1));  
			
		 }
		 s.close(); 
		 s=null;
		 rs=null;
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
		 BigDecimal t_consumeQty = Env.ZERO;
		 MRun run = null;
		 //runList.clear();runList.add(40410);
		 s = con.createStatement();    
		 destroy:
		 for(String ID : runList) 
		 {
			 boolean isParent = false; 
			 Boolean isCommit=true; //====added on 13-11-2016 by shusmita

			 // blocked by shusmita on 05-09-13 
			 /*
			  
			sql =   
			 " SELECT r."+schedulerID+",b."+recipeID+",r."+prodctnQty+",r."+startDate+",b."+materialCode+",b."+actualQty+",r."+startTime +
			 " FROM "+FinishRecipe+" r"+
			 //"(select "+prodctnQty+",  max( "+schedulerID+" ) as schedulerID,max(" +startTime+") as startTime,max("+startDate+") as startDate from "+ FinishRecipe+"where "+schedulerID+"= '"+ID+"' ) as r " +
			 //"Join FRMI b ON (r.schedulerID = b."+schedulerID+") "+
			 " JOIN FRMI b ON (r."+schedulerID+" = b."+schedulerID+") " +
			 " WHERE r."+schedulerID+" = '"+ID+"' and "+materialCode+" > 0" + 
			 "";
			 
			 */
			 
			 // Added by shusmita on 05-09-13
			 
			 sql = "SELECT m.schedulerID,m.recipeID,s.prodctnQty,m.startDate,m.materialCode,m.actualQty,m.startTime" +  
	      		" From "+
	     	 
				 "( SELECT r."+schedulerID+" as schedulerID ,b."+recipeID+" as recipeID,r."+prodctnQty+",r."+stopDate+" as startDate,b."+materialCode+" as materialCode,b."+actualQty+" as actualQty,r."+stopTime +
				 " as startTime FROM "+FinishRecipe+" r"+
				 " JOIN FRMI b ON (r."+schedulerID+" = b."+schedulerID+") " +
				 " WHERE r."+schedulerID+" = '"+ID+"' and "+materialCode+" is not null) m" +  //changed on 08-01-14 from  "+materialCode+" > 0
				 
				 " Join ( SELECT r."+schedulerID+" as schedulerID,b."+recipeID+",sum(b."+actualQty+") as prodctnQty"+
				 " FROM "+FinishRecipe+" r"+
				 " JOIN FRMI b ON (r."+schedulerID+" = b."+schedulerID+") " +
				 " WHERE r."+schedulerID+" = '"+ID+"' and "+materialCode+" is not null" +  //changed on 08-01-14 from  "+materialCode+" > 0
				 " Group by r."+schedulerID+",b."+recipeID+
				 " )s on (m.schedulerID = s.schedulerID) ";
			 
			
			 ResultSet rs = s.executeQuery(sql);  
			 int countRsData=0;
			 while(rs.next())
			 {
				 
				//Data Filter
				 if(!isRunCreated)
				 {
					 t_runID = rs.getString(1);  
					 t_prodProduct = getProductID(rs.getString(2));
					 t_prodQty = rs.getBigDecimal(3,3);	
					 BigDecimal s=new BigDecimal(1000);  //Added by Shusmita on 26-09-13 for getting production qty in Ton
					 t_qnty=t_prodQty.divide(s);         //Added by Shusmita  on 26-09-13 for getting production qty in Ton
					 //Date dt = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss.SSS").parse(rs.getString(4));
					 
					 StringTokenizer token = new StringTokenizer(rs.getString(4));
					 String date = token.nextToken();
					 StringTokenizer token1 = new StringTokenizer(rs.getString(7));
					 String date11 = token1.nextToken();
					 String time = token1.nextToken();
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
				 //t_consumeProduct = getProductID(new StringTokenizer(rs.getString(5), "/").nextToken().toString());  
				 t_consumeProduct = getProductID(rs.getString(5));  
				 String pID=rs.getString(5);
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
					//run.setProductionQty(t_prodQty);
					run.setProductionQty(t_qnty); //Added by Shusmita on 26-09-13 for getting production qty in Ton
					run.setValue(t_runID+"");
					run.setShift(t_Shift);
					run.setAD_Org_ID(1000028);
					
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
					mRunIngredient.setAD_Org_ID(1000028); 
					 
					isSave_Line=mRunIngredient.save();
					if(!isSave_Line)
					{
						isCommit=false; //====added on 13-11-2016 by shusmita
						System.out.println("Line of RUN:"+t_runID+" not saved");
						break ;
					}
					else
						lineCount+=10;    
				 }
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
		//String sql = "SELECT max(value) FROM T_Run where ad_org_id=1000028";
		String sql = "select  value,t_run_id from t_run " +
					"where t_run_id = (select max(t_run_id) from t_run where ad_org_id = 1000028 and isactive = 'Y')"; //changed by Shusmita on 11-02-14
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
	
	//Added by Shusmita for getting max count no from t_run value
	
	private int getLatestRunCount(String sn) { 
		//String sql = "select max(cast(split_part(value,'/','2') as INT)) from t_run where ad_org_id=1000028 and split_part(value,'/','1')= '"+sn+"' ";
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
