package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Driver;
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

import org.adempiere.exceptions.DBException;
import org.compiere.model.MBPartner;
import org.compiere.model.MProduct;
import org.compiere.model.MRun;
import org.compiere.model.MRunIngredient;
import org.compiere.model.PO;
import org.compiere.model.X_M_Batch;
import org.compiere.model.X_M_BatchLine;
//import org.compiere.model.X_T_CBFDailyData;
//import org.compiere.model.X_T_CBFDailyDataFromApp;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.sysnova.model.CBFSendSMS;

import java.sql.PreparedStatement;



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
 *  GetCBFData  
 *
 *  @author     Ayesha @ Sysnova
 *  @version    $Id: GetCBFData.java, 23 dec 2020
 *  @updated	23 dec 2020 
 */     

public class GetCBFData extends SvrProcess 
{ 

	//private Connection con;
	private Driver driver;
	//private final String remoteIP = "172.16.253.241"; //"192.168.151.111";
	private final String DNS = "kfg_06jul2020";
	private int latestRun=0;
	private int latestM_batch=0;
	private int latestM_batchline=0;
	private String sql;
	Statement s;
	ResultSet rs;
	private ArrayList runList = new ArrayList(); 
	private Vector<Integer> runV = new Vector<Integer>();

	private boolean boolParam;
	private Date dateParam;
	private String rangeFrom;
	private String rangeTo;
	private int intParam;
	private BigDecimal bigDecParam;
	private PO record;
    private String msg;
    
    private int latestM_batchclose=0;
    
    
	/** Logger */
	private static CLogger s_log = CLogger.getCLogger(GetCBFData.class); 
	 //live
	final String URL = "jdbc:postgresql://172.16.253.10:5432/adempiere";
	private final String username = "adempiere";  //"sysnova";  
	private final String password = "adempierews";      // "mkhan"    

	 //test
	/*
	final String URL = "jdbc:postgresql://172.16.253.22:5433/ws_15nov2023";
	private final String username = "adempiere";  //"sysnova";  
	private final String password = "adempiere";      // "mkhan"    
	*/
	
	java.sql.Connection con = null;
	
	/**
	 * The prepare function is called first and is used to load parameters which
	 * are passed to the process by the framework. Parameters to be passed are
	 * configured in Report & Process -> Parameter.
	 * 
	 */
	@Override
	protected void prepare() {
		for (ProcessInfoParameter para : getParameter()) {
			if (para.getParameter() == null)
				;
		}
		int recordId = getRecord_ID();  
	}

	/**
	 * The doIt method is where your process does its work
	 */
	@Override
	protected String doIt() throws Exception {  
		appsDataToERP_BatchDataToApps();	
		processAppsIFT();
		return msg;
	}

	protected String appsDataToERP_BatchDataToApps() throws Exception {  
		java.sql.Connection conn = null;
		java.sql.Statement statement = null;
		java.sql.Connection myRemote = null;
		String sql_select ="";
		String sql_insert="";
		Boolean isCommit=true;
		int m_count =0;
		int l_count =0;
		
		int c_count =0;
		
		
		String sql_update ="";
		 
		try{
				//myRemote = java.sql.DriverManager.getConnection(URL, username, password); //URL,"adempiere","adempierews");  //changed by ayesha @15april2025
			try {
				myRemote = java.sql.DriverManager.getConnection(URL, username, password);
			}catch (Exception e) {
				myRemote = java.sql.DriverManager.getConnection(URL, username, password);
			}
		
			//==Mbatch
			String sql_batch = "SELECT coalesce(max(M_Batch_ID),0) FROM M_Batch ";//M_Batch_ID ";
	
			if(myRemote != null)
				statement = myRemote.createStatement();
			
			ResultSet  rs_u = statement.executeQuery(sql_batch);       
			 while(rs_u.next()) 
			 {
				 latestM_batch = rs_u.getInt(1) ;
				
			 }
			 if(rs_u != null)
				 rs_u.close();
			 
									
			sql_select  = " SELECT m_batch_id, value, isactive, created, createdby, c_bpartner_id, branch, startdate, enddate, "
					+ " isclosed, m_batch_uu, ad_org_id, ad_client_id, district, updated, updatedby, line, m_product_id, "
					+ " qty, overheadrate, bpcode"
					+ "   FROM m_batch where M_Batch_ID > "+latestM_batch;
	
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql_select, null);
				ResultSet rs2 = pstmt.executeQuery();
				while (rs2.next())
				{
					 sql_insert =" INSERT INTO m_batch "
							+ " ( m_batch_id, value, isactive, created, createdby, c_bpartner_id, branch, startdate, enddate, " 
											+ " isclosed, m_batch_uu, ad_org_id, ad_client_id, district, updated, updatedby, line,  overheadrate, bpcode )"
											+" VALUES( "+rs2.getInt(1)+", '"+rs2.getString(2)+"', '"+rs2.getString(3)+"', '"+rs2.getTimestamp(4)+"' ,"
											 +rs2.getInt(5) +", "+rs2.getInt(6)+", '"+rs2.getString(7)+"', '"+ rs2.getTimestamp(8)+"' , '"+rs2.getTimestamp(9)+"','"
											 		+ rs2.getString(10) +"', '"+rs2.getString(11)+"', "+rs2.getInt(12)+","+rs2.getInt(13)+ ",'"+rs2.getString(14)+
											 		"', '"+rs2.getTimestamp(15)+"' , "+rs2.getInt(16)+", '"+rs2.getString(17)+"',"+  rs2.getBigDecimal(20) +",'" +rs2.getString(21)+"'"+ ")";
					 
					 if(myRemote != null)
							statement = myRemote.createStatement();
					 int cnt = statement.executeUpdate(sql_insert);//
					 
					if(cnt >0) {
						m_count=m_count+1;
					}
					else
					{
						isCommit=false;
						msg =msg + "remote m_batch table not updated ";
							
					}
					if( isCommit != false){
						 this.commit();
					 }
					 else{
						 if(l_count > 0){
						   msg = msg+"<br> Rolled Back for ID :"+rs2.getInt(1);
						   System.out.println(" Rolled Back for ID :"+rs2.getInt(1));      
						   this.rollback();
						   break ;//destroy;  
						 }
					 }
	
				}
				 if(rs2 != null)
					 rs2.close();
				pstmt.close();
			}catch (SQLException ex)
			{
				log.log(Level.SEVERE, sql_insert.toString(), ex);
				msg =msg+ex.getMessage();
			}	
			statement=null;
					
			//=M_batchLine
			//latestM_batchline = getLatestMbatchline(); 
			statement=null;
			
			//==Mbatchline
			String sql_batchline = "SELECT coalesce(max(M_BatchLine_ID),0) FROM M_BatchLine ";//M_Batch_ID ";
	
			if(myRemote != null)
				statement = myRemote.createStatement();
			
			ResultSet  rs_u2 = statement.executeQuery(sql_batchline);       
			 while(rs_u2.next()) 
			 {
				 latestM_batchline = rs_u2.getInt(1) ;
				
			 }
			 if(rs_u2 != null)
				 rs_u2.close();
			
			
			sql_select = " SELECT ad_client_id, ad_org_id, created, createdby, description, isactive, m_attributesetinstance_id, m_batch_id, m_batchline_id, m_batchline_uu, m_movement_id, movementqty, moveproducttype, m_product_id, qtyonhand, updated, updatedby, mortalityqty, movementdate, pcode, m_movementline_id, last_producedproduct_id, m_locator_id, m_attributesetinstanceto_id "
							+" FROM m_batchline where m_batchline_ID > "+latestM_batchline +" order by m_batchline_ID ";
			
			try
			{
				PreparedStatement pstmt3 = DB.prepareStatement(sql_select, null);
				ResultSet rs3 = pstmt3.executeQuery();
				while (rs3.next())
				{
					
					String description = rs3.getString(5);
					if(description != null && !description.equals("null") && description.contains("'")){
						description = description.replaceAll("'", "");
					}
					 sql_insert = " INSERT INTO m_batchline "
							+"( ad_client_id, ad_org_id, created, createdby, description, isactive, m_attributesetinstance_id, m_batch_id, m_batchline_id, m_batchline_uu, m_movement_id, movementqty, moveproducttype, m_product_id, qtyonhand, updated, updatedby, mortalityqty, movementdate, pcode, m_movementline_id, last_producedproduct_id, m_locator_id, m_attributesetinstanceto_id )"
							+" VALUES ( "+rs3.getInt(1)+","+rs3.getInt(2)+", '"+rs3.getTimestamp(3)+"', "+rs3.getInt(4)+", '"+description+"', '"
								+rs3.getString(6)+"',"+rs3.getInt(7)+","+rs3.getInt(8)+","+rs3.getInt(9)+",'"+rs3.getString(10)+"', "+rs3.getInt(11)+","
								+ rs3.getBigDecimal(12)+",'"+rs3.getString(13)+"', "+rs3.getInt(14)+","+rs3.getBigDecimal(15)+",'"+rs3.getTimestamp(16)+"',"
								+ rs3.getInt(17)+","+rs3.getBigDecimal(18)+", '"+rs3.getTimestamp(19)+"','"+rs3.getString(20)+"',"+rs3.getInt(21)+","
								+ rs3.getInt(22)+","+ rs3.getInt(23)+","+ rs3.getInt(24)+")";
															 
					 if(myRemote != null)
							statement = myRemote.createStatement();
					 int cnt = statement.executeUpdate(sql_insert);//
					 
					if(cnt >0) {
						l_count=l_count+1;
					}
					else
					{
						isCommit=false;
						msg =msg + "remote m_batchLine table not updated ";
							
					}
					if( isCommit != false){
						 this.commit();
					 }
					 else{
						 if(l_count > 0){
						   msg = msg+" Rolled Back for ID :"+rs3.getInt(9);
						   System.out.println(" Rolled Back for ID :"+rs3.getInt(9));       
						   this.rollback();
						   break ;//destroy;  
						 }
					 }
	
				}
				rs3.close();
				pstmt3.close();
			}catch (SQLException ex)
			{
				log.log(Level.SEVERE, sql_select.toString(), ex);
				msg =msg+ex.getMessage();
			}	
			statement=null;
					
			//===================
			latestRun = getLatestRun(); 		 
			 sql = "  SELECT t_cbfdailydata_id, ad_user_id, bpcode, longitude, latitude, created, updated, updatedby, batch, "
					+" intime, birdnumber, birdage, mortality, averageweight, starterfeed, growerfeed, finisherfeed, outtime, suggestion, "
					+"  processed, pcode, feedcode1, feedcode2, feedcode3, feedqty1, feedqty2, feedqty3, visitdate, productiondate, transitmortality,appversion,userid,description"
					+ " ,diseasename,selectedMortReason  " //added @25mar2025@ayesha 34 , 35 
					+"  FROM t_cbfdailydata "
					+"  where t_cbfdailydata_id > "+latestRun 
					+"  order by t_cbfdailydata_id ";
			 
			 if(myRemote != null)
					statement = myRemote.createStatement();
			 rs = statement.executeQuery(sql);//
			 		
			 int countRsData=0;	
			 try
			 {
				 while(rs.next()) 
				 {
					 
					 String  sql1 =   " INSERT INTO t_cbfdailydata "
					  +" (ad_user_id, bpcode, longitude, latitude, created, updated, updatedby, batch, intime, birdnumber, birdage, mortality, "
					  +" averageweight, starterfeed, growerfeed, finisherfeed, outtime, suggestion,  processed,  pcode, feedcode1, "
					  +" feedcode2, feedcode3, feedqty1, feedqty2, feedqty3, visitdate, productiondate,t_cbfdailydata_id, transitmortality,appversion,userid,description"
					  + " ,diseasename,selectedMortReason "
					  + ") "
					+" VALUES("+rs.getInt(2)+", '"+rs.getString(3)+"', "+rs.getBigDecimal(4)+", "+rs.getBigDecimal(5)+", '"+rs.getTimestamp(6)+"', '"+rs.getTimestamp(7)+"', "
							+ rs.getInt(8)+", '"+rs.getString(9)+"', '"+rs.getString(10)+"', "+rs.getBigDecimal(11)+", "+rs.getBigDecimal(12)+", "
							+rs.getBigDecimal(13)+", "+rs.getBigDecimal(14)+", "+rs.getBigDecimal(15)+", "+rs.getBigDecimal(16)+", "+rs.getBigDecimal(17)+", '"+rs.getString(18)+"', '"+rs.getString(19)+"', '"
							+ rs.getString(20)+"', '"+rs.getString(21)+"',  '"+rs.getString(22)+"', '"+rs.getString(23)+"', '"+rs.getString(24)+"',"
									+rs.getBigDecimal(25)+", "+rs.getBigDecimal(26)+", "+rs.getBigDecimal(27)+", '"+rs.getTimestamp(28)+"', '"+rs.getTimestamp(29)+"',"+rs.getInt(1)+", "+rs.getBigDecimal(30)+" , '"+rs.getString(31)+"', '"+rs.getString(32)+"', '"+rs.getString(33)+"' "
									+" , '"+rs.getString(34)+"', '"+rs.getString(35)+"' " //added @25mar2025@ayesha 34 , 35 
									+ ")";
				 			 
					int no = DB.executeUpdate(sql1,get_TrxName());
					if(no >0) {
						countRsData=countRsData+1;
					}
					else
					{
						isCommit=false;
						msg =msg + "remote t_cbfdailydata table not updated ";
						
					}
					
					if( isCommit != false){
						 this.commit();
					 }
					 else{
						 if(countRsData > 0){
						   msg = msg+"<br> Rolled Back for ID :"+rs.getInt(1);
						   System.out.println(" Rolled Back for ID :"+rs.getInt(1));       
						   this.rollback();
						   break ;//destroy;  
						 }
					 }		 			
				 }
			}catch (SQLException ex)
			{
				log.log(Level.SEVERE, sql.toString(), ex);
				msg =msg+ex.getMessage();
			}
			 				 		 
			rs.close();
			 
			//===================close batch update
			String sql_batchclose = "SELECT coalesce(min(M_Batch_ID),0) FROM M_Batch where isclosed ='N' ";//M_Batch_ID ";
	
			if(myRemote != null)
				statement = myRemote.createStatement();
			
			ResultSet  rs_r = statement.executeQuery(sql_batchclose);       
			 while(rs_r.next()) 
			 {
				 latestM_batchclose = rs_r.getInt(1) ;
				
			 }
			 if(rs_r != null)
				 rs_r.close();
			 
			sql_select="";						
			sql_select  = " SELECT M_Batch_ID  FROM m_batch where M_Batch_ID >= "+latestM_batchclose +" and isclosed ='Y' "
					+ " order by M_Batch_ID ";
	
			try
			{
				PreparedStatement pstmt4 = DB.prepareStatement(sql_select, null);
				ResultSet rsr = pstmt4.executeQuery();
				while (rsr.next())
				{
					int M_Batch_ID = rsr.getInt(1);
					 sql_update =" Update M_Batch set isclosed ='Y' where M_Batch_ID = "+M_Batch_ID;
					 if(myRemote != null)
							statement = myRemote.createStatement();
					 int cnt = statement.executeUpdate(sql_update);//
					 
					if(cnt >0) {
						c_count=c_count+1;
					}
					else
					{
						isCommit=false;
						msg =msg + "remote m_batch table not updated/closed ";
							
					}
					if( isCommit != false){
						 this.commit();
					 }
					 else{
						 if(c_count > 0){
						   msg = msg+"<br> Rolled Back for ID :"+rsr.getInt(1);
						   System.out.println(" Rolled Back for ID :"+rsr.getInt(1));      
						   this.rollback();
						   break ;//destroy;  
						 }
					 }
	
				}
				
				if(rsr != null)
					 rsr.close();
				pstmt4.close();
			}catch (SQLException ex)
			{
				log.log(Level.SEVERE, sql_select.toString(), ex);
				msg =msg+ex.getMessage();
			}	
			statement=null;
			//end
			 
			myRemote.close();
				
			 msg = msg+"Total t_cbfdailydata saved: = "+countRsData+"\nTotal remote M_batch updated: "+m_count+"\nTotal remote M_batchLine "
			 		+ "Updated: "+l_count+"\nTotal remote M_batch closed: "+c_count;//runList.size();   
	
		}
		catch(Exception e){
				return "Could not Connect to 10 Server.Please contact System Admin\n"+e.getMessage()+"<br>"+msg;
		}
		
		return msg; 
	}
	
	private int getProductID(String Value){
	    return DB.getSQLValue(get_TrxName(), "SELECT M_Product_ID FROM M_Product WHERE value= '"+Value+"' ");		
	}
	
	private int getLatestRun() { 
		String sql = "SELECT coalesce(max(T_CBFDailyData_ID),0) FROM T_CBFDailyData ";//t_cbfdailydata ";
		return DB.getSQLValue(get_TrxName(), sql);
	}
	private int getLatestMbatch() { 		
		return DB.getSQLValue(get_TrxName(), sql);
	}
	private int getLatestMbatchline() { 
		String sql = "SELECT coalesce(max(M_Batchline_ID),0) FROM M_Batchline ";//M_Batch_ID ";
		return DB.getSQLValue(get_TrxName(), sql);
	}
	
	//@15april2025
	
	/*
	 * IFT from CBF @12may2024@
	 */
	private String processAppsIFT() {
		//
		java.sql.Statement statement = null;
		java.sql.Connection myRemote = null;
		String sql_select = "";
		String sql_insert = "";
		Boolean isCommit = true;
		int m_count = 0;
		int l_count = 0;
		int c_count = 0;
		rs = null;

		String sql_update = "";
		Timestamp movementdate = null;

		try {
			
			try {
				myRemote = java.sql.DriverManager.getConnection(URL, username, password);
			}catch (Exception e) {
				myRemote = java.sql.DriverManager.getConnection(URL, username, password);
			}
			
			statement = null;

			String sql = " select " + "	tci.t_cbf_ift_id , tci.from_m_batch_id ,tci.to_m_batch_id , tci.movementdate  "
					+ "	,coalesce(tci.starter_qty,0) , coalesce(tci.grower_qty,0) ,coalesce(tci.finisher_qty,0)"
					+ " , tci.paidamt , tci.transferby_code,tci.ad_org_ID  " + " FROM t_cbf_ift tci " + " where  "
					+ "	tci.processed ='N' and tci.isreceived ='Y' " + "  order by tci.t_cbf_ift_id "
				//	+ " fetch first 100 row only"
					+ "  ";

			if (myRemote != null)
				statement = myRemote.createStatement();
			rs = statement.executeQuery(sql);//

			int countRsData = 0;
			int countCommitedData = 0;
			try {
				while (rs.next()) {
					isCommit = true;
					movementdate = null;
					// = save data in our table IFT
					int t_cbf_ift_id = rs.getInt(1); // t_cbf_ift_id
					int from_m_batch_id = rs.getInt(2); // from_m_batch_id
					int to_m_batch_id = rs.getInt(3); // to_m_batch_id
					movementdate = rs.getTimestamp(4); // movementdate
					BigDecimal starter_qty = rs.getBigDecimal(5);
					BigDecimal grower_qty = rs.getBigDecimal(6);
					BigDecimal finisher_qty = rs.getBigDecimal(7);
					BigDecimal paidamt = rs.getBigDecimal(8);
					MBPartner bp = MBPartner.get(Env.getCtx(), "" + rs.getString(9));
					int org_ID = rs.getInt(10);
					System.out.println("t_cbf_ift_id "+t_cbf_ift_id );
					
					if(paidamt.compareTo(Env.ZERO) == 1 && bp == null) {
						isCommit = false;
						msg = msg + "\npaid farmer not found ";
					}

					X_M_Batch frombatch = new X_M_Batch(Env.getCtx(), from_m_batch_id, get_TrxName());
					X_M_Batch tobatch = new X_M_Batch(Env.getCtx(), to_m_batch_id, get_TrxName());
					
					if(frombatch.isClosed()) {				
						isCommit = false;
						msg = msg + "\nFrom Batch is closed.";
					}
					
					if(tobatch.isClosed()) {				
						isCommit = false;
						msg = msg + "\nTo Batch is closed.";
					}	
					
					paidAmtentered = false;
					
					if (starter_qty.compareTo(Env.ZERO) == 1 && isCommit) {

						ArrayList productList = getproduct_ID_by_type(from_m_batch_id, "starter");

						if (productList.size() <= 0) {
							isCommit = false;
							msg = msg + "Starter productList not found ";
						} else {
							boolean isIFT_Starter = saveIFT(productList, starter_qty, movementdate, frombatch, tobatch, bp,
									paidamt);
							if (!isIFT_Starter) {
								isCommit = false;
								msg = msg + " Starter IFT not saved. [" + frombatch.getValue() + " to "
										+ tobatch.getValue() + "]";
							}
						}
					}

					if (grower_qty.compareTo(Env.ZERO) == 1 && isCommit) {

						ArrayList productList = getproduct_ID_by_type(from_m_batch_id, "grower");

						if (productList.size() <= 0) {
							isCommit = false;
							msg = msg + "Grower productList not found ";
						} else {
							boolean isIFT_Starter = saveIFT(productList, grower_qty, movementdate, frombatch, tobatch, bp,
									paidamt);
							if (!isIFT_Starter) {
								isCommit = false;
								msg = msg + " Grower IFT not saved. [" + frombatch.getValue() + " to "
										+ tobatch.getValue() + "]";
							}
						}
					}

					if (finisher_qty.compareTo(Env.ZERO) == 1 && isCommit) {

						ArrayList productList = getproduct_ID_by_type(from_m_batch_id, "finisher");

						if (productList.size() <= 0) {
							isCommit = false;
							msg = msg + "Finisher productList not found ";
						} else {
							boolean isIFT_Starter = saveIFT(productList, finisher_qty, movementdate, frombatch, tobatch, bp,
									paidamt);
															
							if (!isIFT_Starter) {
								isCommit = false;
								msg = msg + " Finisher IFT not saved. [" + frombatch.getValue() + " to "
										+ tobatch.getValue() + "]";
							}
						}
					}
					
					
					//for sms @27mar2025
					if(isCommit) {
						//send sms
						CBFSendSMS cbfsms = new CBFSendSMS();
						boolean iscommit = cbfsms.CBFSMS(get_TrxName(),movementdate,from_m_batch_id, "IFT"
								,Env.ZERO,starter_qty.negate(),grower_qty.negate(),finisher_qty.negate()
								,Env.ZERO.negate(),Env.ZERO							
								,null);
						if (iscommit) {
							iscommit = cbfsms.CBFSMS(get_TrxName(),movementdate,to_m_batch_id, "IFT"
								,Env.ZERO,starter_qty,grower_qty,finisher_qty,Env.ZERO,Env.ZERO							
								,null);
						}
						if (!iscommit) {
							isCommit = false;
							msg = msg + " SMS not send. [" + frombatch.getValue() + " to "
									+ tobatch.getValue() + "]";
						}
					}
					//end
					
					
					if(isCommit) {
						java.sql.Connection myRemote1 = null;
						PreparedStatement pstmt1= null;
						myRemote1 = java.sql.DriverManager.getConnection(URL, username, password);
						myRemote1.setAutoCommit(false);

						if (myRemote1 != null) {
							String sql1 = " Update t_cbf_ift "
									+ " set processed ='Y' , processed_date = '"+movementdate+"' "
									+ " where  t_cbf_ift_ID = " + t_cbf_ift_id;

							pstmt1 = myRemote1.prepareStatement(sql1.toString());
							int a = pstmt1.executeUpdate();

							if (a <= 0) {
								isCommit = false;
							}
						}
										
						if (isCommit != false) {
							myRemote1.commit();						
						} else {
							System.out.println(":========Transaction rollbacking start=============");
							try {
								myRemote1.rollback();
							} catch (Exception e1) {
								
							}
						}
					}
					

					if (isCommit) {
						this.commit();
						countCommitedData++;
					} else {
						if (countRsData > 0) {
							msg = msg + " Rolled Back for ID :" + rs.getInt(1);
							System.out.println(" Rolled Back for ID :" + rs.getInt(1));
							this.rollback();
							break;// destroy;
						}
					}
				}
			} catch (SQLException ex) {
				log.log(Level.SEVERE, sql, ex);
				msg = msg + ex.getMessage();
			}

			rs.close();
			statement = null;
			myRemote.close();

			if(countCommitedData > 0) {
				msg= msg + "\nProcessed IFT: "+countCommitedData;
			}

		} catch (Exception e) {
			msg = msg + "Could not Connect to 10 Server.Please contact System Admin\n" + e.getMessage();
		}
		return msg;
	}
	

	boolean paidAmtentered = false;
	private boolean saveIFT(ArrayList productList, BigDecimal moveqty, Timestamp movementdate, X_M_Batch frombatch,
			X_M_Batch tobatch, MBPartner bp, BigDecimal paidamt) {
		boolean isCommit = true;

		BigDecimal remqty = moveqty;
		BigDecimal iftQty = Env.ZERO;
		Boolean isEnter = true;

		for (int i = 0; i < productList.size() && (isEnter == true); i++) {
			Vector dataLine = (Vector) productList.get(i);
			int M_Product_ID = (Integer) dataLine.get(0);
			BigDecimal lineqty = (BigDecimal) dataLine.get(1);
			BigDecimal marketprice = getMarketprice(frombatch.get_ID(), M_Product_ID);

			if (lineqty.compareTo(Env.ZERO) <= 0) {
				continue;
			}

			if (remqty.compareTo(lineqty) > 0) {
				isEnter = true;
				iftQty = lineqty;
				remqty = remqty.subtract(lineqty);
			} else {
				isEnter = false;
				iftQty = remqty;
			}

			MProduct product = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());

			// ---into batchline from
			X_M_BatchLine bline = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			bline.setM_Batch_ID(frombatch.get_ID());
			bline.setMoveProductType("IFT");
			bline.setMovementQty(iftQty.negate());
			bline.setQtyOnHand(iftQty.negate());
			bline.setM_Product_ID(M_Product_ID);
			bline.setMovementDate(movementdate);
			bline.setpcode(product.getValue());

			if(bp != null  && !bp.equals("null") ) {
				if (  frombatch.getC_BPartner_ID() == bp.getC_BPartner_ID() && paidamt.compareTo(Env.ZERO) == 1 && paidAmtentered==false) {
					bline.setPaidAmt(paidamt);
					paidAmtentered=true;
				}
			}

			if (marketprice != null && marketprice.compareTo(Env.ZERO) == 1) {
				bline.setMarketPrice(marketprice);
			}

			if (!bline.save()) {
				isCommit = false;
				System.out.println("QtyOnhand not updated for IFT Product");
				msg = msg + " QtyOnhand not updated for IFT Product " + product.getValue();
			} else {

				// ============== to batch
				if (tobatch.get_ID() > 0 && isCommit) {
					X_M_BatchLine bline2 = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
					bline2.setM_Batch_ID(tobatch.get_ID());
					bline2.setMoveProductType("IFT");
					bline2.setMovementQty(iftQty);
					bline2.setQtyOnHand(iftQty);
					bline2.setM_Product_ID(M_Product_ID);
					bline2.setRef_M_BatchLine_ID(bline.getM_BatchLine_ID());
					bline2.setMovementDate(movementdate);
					bline2.setpcode(product.getValue());
					
					if(bp != null  && !bp.equals("null") ) {
						if (tobatch.getC_BPartner_ID() == bp.getC_BPartner_ID() && paidamt.compareTo(Env.ZERO) == 1 && paidAmtentered==false) {
							bline2.setPaidAmt(paidamt);
							paidAmtentered=true;
						}
					}

					if (marketprice != null && marketprice.compareTo(Env.ZERO) == 1) {
						bline2.setMarketPrice(marketprice);
					}

					if (!bline2.save()) {
						isCommit = false;
						System.out.println("QtyOnhand not updated for IFT Product");
						msg = msg + " QtyOnhand not updated for IFT Product " + product.getValue();
					} else {
						bline.setRef_M_BatchLine_ID(bline2.getM_BatchLine_ID());
						if (!bline.save()) {
							isCommit = false;
							System.out.println("QtyOnhand not updated for IFT Product");
							msg = msg + " QtyOnhand not updated for IFT Product " + product.getValue();
						}
					}
				}
			}
		}

		return isCommit;

	}

	private ArrayList getproduct_ID_by_type(int from_m_batch_id, String pType) {
		ArrayList productList = new ArrayList();

		String sql = " select  " + "	mp.m_product_id , coalesce (sum(mb.qtyonhand),0) qtyonhand "
				+ " from m_batchline mb  " + "	join m_product mp on (mp.m_product_id= mb.m_product_id) " + " where  "
				+ "	mb.m_batch_id = " + from_m_batch_id
				+ "	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )  "
				+ "	and exists (select 1,name from m_product_category mpc  "
				+ "				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id) "
				+ "	and lower(mp.name) like '%" + pType + "%' " + " group by  " + "	mp.m_product_id " + " having  "
				+ "	coalesce (sum(mb.qtyonhand),0) > 0";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				productList.add(line);

			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return productList;
	}

	private BigDecimal getMarketprice(int m_Batch_ID, int m_Product_ID) {

		BigDecimal rate = Env.ZERO;

		String sql = "select  " + "	coalesce (mb.marketprice ,0) " + "from  " + "	m_batchline mb  " + "where "
				+ "	mb.m_batch_id  = " + m_Batch_ID + "  and mb.moveproducttype ='Feed' " + "	and mb.m_product_id = "
				+ m_Product_ID + " " + " order by  " + "	mb.m_batchline_ID desc " + "	fetch first row only  "
				+ " ";

		System.out.println("getBatch::sql" + sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());// get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				rate = rs.getBigDecimal(1);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return rate;
	}
}
