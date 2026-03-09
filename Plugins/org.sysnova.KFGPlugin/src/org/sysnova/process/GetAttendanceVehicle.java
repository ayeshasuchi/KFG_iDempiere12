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

import org.bouncycastle.util.Times;
import org.compiere.model.X_T_AttendanceAllLocationNode;
import org.compiere.model.X_T_VehicleAttendance;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.AdempiereUserError;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.eevolution.model.X_HR_Attendance;
import org.eevolution.model.X_HR_Employee;

/**
 * GetAttendance Vehicle @Ayesha@03Apr2023
 * 
 */

public class GetAttendanceVehicle extends SvrProcess {

	private static Connection con = null;
	static Connection conn = null;
	private int m_AD_Org_ID = 0;
	private Timestamp dateFrom;
	private Timestamp dateTo;
	private int m_node_no = 0;
	
	protected void prepare() {

		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++) {
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("dd1"))
				dateFrom = (Timestamp) para[i].getParameter();
			else if (name.equals("dd2"))
				dateTo = (Timestamp) para[i].getParameter();
			else if (name.equals("AD_Org_ID"))
				m_AD_Org_ID = para[i].getParameterAsInt();
			else if (name.equals("node_no"))
				m_node_no = para[i].getParameterAsInt();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);

		}
	}

	String emplist = "";
	String org_Node_ID = "";
	int node_no = 0;
	int login_user_ID = Env.getAD_User_ID(Env.getCtx());
	int cnt = 0;
	int max_timestamp = 0 ;
	int T_AttendanceAllLocationNode_ID =0;

	@Override
	protected String doIt() throws Exception {

		PreparedStatement pstmtNode = null;
		ResultSet rsetNode = null;
		PreparedStatement pstmtEmp = null;
		ResultSet rsetEmp = null;

		try {
			String sqlNodeno = "select nodeno,ad_org_id,VehicleAttendanceTime,T_AttendanceAllLocationNode_ID from T_AttendanceAllLocationNode where isactive='Y' and type='VH'";
			if (m_AD_Org_ID> 1) {
				sqlNodeno = sqlNodeno + " and ad_org_id=" + m_AD_Org_ID + " ";
			}
			if (m_node_no> 1) {
				sqlNodeno = sqlNodeno + " and nodeno=" + m_node_no + " ";
			}

			//sqlNodeno =sqlNodeno+" fetch first 1 row only";
			
			pstmtNode = DB.prepareStatement(sqlNodeno.toString(), get_TrxName());
			rsetNode = pstmtNode.executeQuery();

			while (rsetNode.next()) {
				
				max_timestamp = 0 ;
				T_AttendanceAllLocationNode_ID=0;

				node_no = rsetNode.getInt(1);
				max_timestamp = rsetNode.getInt(3);
				T_AttendanceAllLocationNode_ID = rsetNode.getInt(4);
				
				if(max_timestamp <= 0) {
					Timestamp jul1st =   Timestamp.valueOf("2023-07-01 00:00:00");					
					long unixTimestamp = jul1st.getTime()/1000L;
					max_timestamp= (int) unixTimestamp;
				}
								
				CheckDataCard(node_no);
			}

		} catch (Exception e) {
			e.printStackTrace();
			throw new AdempiereUserError (""+e.getMessage());
		} finally {
			DB.close(rsetNode, pstmtNode);
			rsetNode = null;
			pstmtNode = null;
		}

		DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		java.util.Date currentDate = new java.util.Date();
		String msg = cnt+" Record inserted."
				+ " <br>completed on: " + dateFormat.format(currentDate);
		return msg;
	}

	@SuppressWarnings("deprecation")
	private void CheckDataCard(int node_no) throws ParseException {

		//int count1 = 0;
		ResultSet rs = null;
		PreparedStatement pstmt1 = null;
		try {
			loadMySqlDriver();
			connectToDatabase();
			
			/*
			String sql = "Select  T_VehicleAttendance_ID FROM T_VehicleAttendance "
					+" WHERE node_no = "+node_no
					+"  and to_char(DT_Date,'YYYY-DD-MM') >=   to_char('"+dateFrom+"'::date,'YYYY-DD-MM') "
					+"  and to_char(DT_Date,'YYYY-DD-MM') <=   to_char('"+dateTo+"'::date,'YYYY-DD-MM') "
					+ " fetch first row only " ;
			
			int exist_ID = DB.getSQLValue(get_TrxName(), sql);
			
			if(exist_ID > 0) {
				
				 sql = "DELETE FROM T_VehicleAttendance "
					+" WHERE node_no = "+node_no
					+"  and to_char(DT_Date,'YYYY-DD-MM') >=   to_char('"+dateFrom+"'::date,'YYYY-DD-MM') "
					+"  and to_char(DT_Date,'YYYY-DD-MM') <=   to_char('"+dateTo+"'::date,'YYYY-DD-MM') "
					+ " " 
					;
				int no = DB.executeUpdateEx(sql.toString(), get_TrxName());
				
				if(no <= 1) {
					throw new AdempiereUserError ("T_VehicleAttendance Delete not done");
				}
				
			}
			*/
			
			Timestamp DTData = null;
			String NSql = null;

			NSql = "Select FROM_UNIXTIME(timestamp),employeeID,deviceID, e.name  , CAST(ar.employeeID AS INT) as eID"
					+ ", timestamp "
					+ " from  Attendance_Record ar " 
					+ " join Employee e on (e.id = ar.employeeID) "
					//+ " Where timestamp >= UNIX_TIMESTAMP('" + dateFrom + "') " 
					//+ " and timestamp <= UNIX_TIMESTAMP('" + dateTo + "') " 
					+ " where  deviceID = " + node_no + " "
					+ " and timestamp >  " +max_timestamp
					+ ""
					+ "";

			pstmt1 = con.prepareStatement(NSql);
			rs = pstmt1.executeQuery();

			while (rs.next()) {
				String w_no = "" + rs.getString(5);
				int DeviceID = rs.getInt(3);
				DTData = rs.getTimestamp(1);

				String w_no2 = "" + rs.getString(2);
				String vehname = "" + rs.getString(4);
				
				int timestamp_veh = rs.getInt(6);

				if (DTData != null && w_no != null) {
					try {

						X_T_VehicleAttendance vehAtt = new X_T_VehicleAttendance(Env.getCtx(), 0, get_TrxName());
						vehAtt.setwork_no(w_no);
						vehAtt.setdt_date(DTData);
						vehAtt.setnode_no(DeviceID);
						vehAtt.setReferenceNo(w_no2);
						vehAtt.setDept("VEH");
						vehAtt.setVehicle_Reg_No(vehname);
						vehAtt.setVehicleAttendanceTime(timestamp_veh);

						if (vehAtt.save()) {
							cnt++;
							System.out.println("Swipe data inserting for node " + node_no);
							
							////////////////////////////////////////////
							
							X_T_AttendanceAllLocationNode nodeAlloc = new X_T_AttendanceAllLocationNode(Env.getCtx(),T_AttendanceAllLocationNode_ID, get_TrxName());
							nodeAlloc.setVehicleAttendanceTime(timestamp_veh);

							if (!nodeAlloc.save()) {
								System.out.println("T_AttendanceAllLocationNode not updated for node " + node_no);
								return;
							}
							else {								
							}
							//////////////////////////////////																					
						} else {
							return;
						}
					} catch (Exception e) {
						System.out.println(e);
					}

					/*
					if (cnt >= 6)
						break;
					*/
				}
			}
			System.out.println("Successful Swipe updated for node " + node_no);
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DB.close(rs, pstmt1);
		}
	}

	private boolean connectToDatabase() throws SQLException {
		// TODO Auto-generated method stub
		String connectionUrl = "jdbc:mysql://172.16.253.253:3306/Attendance";
		try {
			con = DriverManager.getConnection(connectionUrl, "attend", "d@nc3");
			System.out.println(con);
			System.out.println(Level.INFO);
			log.log(Level.INFO, "Connected to database OK");
			return true;
		} catch (SQLException e) {
			log.log(Level.SEVERE, "Cannot connect to database, reason:" + e.toString());
			System.out.println("can not connect to database" + e.toString());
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
			log.log(Level.SEVERE, "Cannot load the driver, reason:" + e.toString()
					+ "Probably the JData4_0.jar is not in the classpath");
			throw new SQLException(e.toString());
		}
	}

}