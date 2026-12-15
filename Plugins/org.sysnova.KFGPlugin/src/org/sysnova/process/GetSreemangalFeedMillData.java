package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.StringTokenizer;
import java.util.logging.Level;

import org.compiere.model.MRun;
import org.sysnova.model.MRunIngredient;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;

/*
 * by shyamal@sysnova.com
 * date: 14-09-2026 
 */

public class GetSreemangalFeedMillData extends SvrProcess {

	private Connection con;
	private String latestRun;
	private String sql;
	Statement s;
	String trxName=null;
	Trx trx = null;
	private String msg="No data found to Insert";
	int T_Run_ID = 0;
	/** Logger */
	private static CLogger s_log = CLogger.getCLogger(GetSreemangalFeedMillData.class);

	@Override
	protected void prepare() {
		for (ProcessInfoParameter para : getParameter()) {
			if (para.getParameter() == null)
				;
		}
		try {
			connectURL();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void connectURL() throws SQLException {

	String connectionUrl = "jdbc:sqlserver://192.168.155.57:1433;" + "databaseName=FSProductData;";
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

			try {
				Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
			} catch (ClassNotFoundException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		} finally {
		}
	}

	/**
	 * The doIt method is where your process does its work
	 */
	@Override
	protected String doIt() throws Exception {
		ResultSet rs=null;
		Boolean isCommit = true; // ====added on 13-11-2016 by shusmita
		try {
		trxName = Trx.createTrxName("SreemangalFeedMillData");
		trx = Trx.get(trxName, true);
		
		int count = 0;
		int no = 0;
		T_Run_ID = 0;
		if (con == null) {
			return "Unable to conncet with sqlserver ";
		}
		latestRun = getLatestRun();
		if (latestRun == null || latestRun.equals("")) {
			latestRun = "1";
			no = Integer.parseInt(latestRun);
		} else {
			no = Integer.parseInt(latestRun);
		}

		String t_runID = "";
		int t_prodProduct = 0;
		String repeteProductID = "";
		String repeteConsumeID = "";
		Timestamp t_movemetdate = null;
		BigDecimal t_prodQty = Env.ZERO;
		boolean isRunCreated = false;
		boolean isSave_Line = false;
		int lineCount = 10;
		int recordcount=0;
		String t_Shift = "";

		int t_consumeProduct = 0;
		String pcode = "";
		String ccode = "";
		BigDecimal t_consumeQty = Env.ZERO;
		MRun run = null;
		s = con.createStatement();
			boolean isParent = false;
			
			sql="select \n"
					+ " LEFT(pd.CycleID, CHARINDEX('_', pd.CycleID + '_') - 1) as scheduleId,\n"
					+ " pd.recipeid, pde.weightresult as issueqty,pd.starttime,\n" 
					+ " LEFT(pde.materialnumber, CHARINDEX('/', pde.materialnumber+'/')-1) as materialnumber,\n"
					+ " pd.batchnumber,pd.weigthresult as producedqty,pd.CycleID \n"
					//+ ",pd.weigthresult as producedqty, pde.weightresult as issueqty\n"
					+ " from\n"
					+ "    FSProductData.dbo.FS_ProcessData pd\n"
					+ "    Join FSProductData.dbo.FS_ProcessEntryData pde on(pd.cycleid = pde.cycleid)\n"
					+ " where\n"
					+ " pd.Status = 0\n"
					+ " and pde.materialnumber != 'premix' \n"
					+ " and pd.starttime>='2026-07-01' \n"
					+ " and LEFT(pd.CycleID, CHARINDEX('_', pd.CycleID + '_') - 1) > "+no+" \n" //    --LatestRun (T_Run.value)\n"
					+ "order by scheduleId";
			
			rs = s.executeQuery(sql);
			int countRsData = 0;

			String old_t_runID="";
			while (rs.next()) {
				//try
				count++;
				if(count==28)
				{
					System.out.println();
				}
				pcode = "";
				ccode = "";
				// end
				t_runID = rs.getString(1);
				
				if(old_t_runID!="" && !old_t_runID.equals(t_runID))
				{
					isRunCreated=false;
				}
				if(old_t_runID!="" && !old_t_runID.equals(t_runID))
				{
					if (trx != null) {
				        trx.commit();
				        trx.close();
				        trx = null;
				        trxName = null;
					}
				}
				if (trxName == null) {
				    trxName = Trx.createTrxName("SreemangalFeedMillData");
				    trx = Trx.get(trxName, true);
				}
					// Data Filter
				if (!isRunCreated) {
					///t_runID = rs.getString(6);
					t_runID = rs.getString(1);
					if (rs.getString(2).contains("/")) {
						t_prodProduct = getProductID(new StringTokenizer(rs.getString(2), "/").nextToken().toString());
						pcode = new StringTokenizer(rs.getString(2), "/").nextToken().toString();
					} else {
						t_prodProduct = getProductID(rs.getString(2));
						pcode = rs.getString(2);
					}

					StringTokenizer token = new StringTokenizer(rs.getString(4));
					String date = token.nextToken();
					String time = token.nextToken();
					int hour = Integer.parseInt(time.substring(0, 2));
					int minute = Integer.parseInt(time.substring(3, 5));
					Date move = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").parse(rs.getString(4));
					
					t_Shift = shiftCalc(hour, minute);
					if (hour >= 0 && hour <= 5) {
						t_movemetdate = getYesterday(new Timestamp(move.getTime()), 1);
					} else {
						t_movemetdate = new Timestamp(move.getTime());
					}
				}

				ccode = "";

				if (rs.getString(5).contains("/")) {
					t_consumeProduct = getProductID(new StringTokenizer(rs.getString(5), "/").nextToken().toString());
					ccode = new StringTokenizer(rs.getString(5), "/").nextToken().toString();
				} else {
					t_consumeProduct = getProductID(rs.getString(5));
					ccode = rs.getString(5);
				}
				repeteProductID = rs.getString(2);

				repeteConsumeID = rs.getString(5);

				t_consumeQty = rs.getBigDecimal(3, 15);

				try {
					// Object Saving Start..
					if (!isRunCreated) {
						t_prodQty = Env.ZERO;

						///t_prodQty = getProducedQty(ID);
						t_prodQty = rs.getBigDecimal(7);

						if (t_prodQty.compareTo(Env.ZERO) == 1) {
							t_prodQty = t_prodQty.divide(new BigDecimal(1000), 10, BigDecimal.ROUND_HALF_UP);
						}

						isParent = true;
						run = new MRun(getCtx(), 0, trxName);
						run.setM_Product_ID(t_prodProduct);
						run.setMovementDate(t_movemetdate);
						run.setDescription("Sreemangal PLC Repeat Production:"+t_runID);
						run.setProductionQty(t_prodQty);
						run.setValue(t_runID + "");
						run.setShift(t_Shift);
						run.setAD_Org_ID(1000336);
					///	run.setType("B"); // ==Added by shusmita on 03-01-2019

						run.setpcode(pcode);

						boolean isSave = run.save();
						if (!isSave) {
							isCommit = false;
							System.out.println("RUN:" + t_runID + " not saved");
							break;
						} else {
							isRunCreated = true;
							System.out.println("RUN:" + t_runID + "  saved");
						}
					}
					MRunIngredient mRunIngredient = null;
					if (isRunCreated && t_consumeQty.compareTo(Env.ZERO) == 1) {
						isParent = false;
						mRunIngredient = new MRunIngredient(run);
						mRunIngredient.setDescription("Sreemangal Repeat Production Line: ");
						mRunIngredient.setM_Product_ID(t_consumeProduct);
						mRunIngredient.setMovementQty(t_consumeQty);
						mRunIngredient.setLine(lineCount);
						mRunIngredient.setAD_Org_ID(1000336);

						mRunIngredient.setpcode(ccode);

						isSave_Line = mRunIngredient.save();
						if (!isSave_Line) {
							isCommit = false;
							System.out.println("Line of RUN:" + t_runID + " not saved");
							break;
						} else {
							lineCount += 10;
							recordcount+=1;
							msg = recordcount+": Record created";
						}
						
						old_t_runID=t_runID;
					}
					System.out.println("Data Inserted for schedule ID:" + t_runID);

				} catch (Exception ee) {
					isCommit = false;
					String product = "";
					if (isParent)
						product = repeteProductID;
					else
						product = repeteConsumeID;

					System.out.println("RUN ID =" + t_runID + "Product = " + product);
					msg = "Product :" + product + " is not available for RUN :" + t_runID + " in ERP System!";
					ee.printStackTrace();
					countRsData++;
					break;
				}
			}
		}catch (Exception e) {
			// TODO: handle exception
		}
		finally {
			 if (trx != null) 
			 {
		        if (isCommit) {
		            trx.commit();
		        } else {
		            trx.rollback();
		        }
			 }
		    if (rs != null)
		        rs.close();

		    if (s != null)
		        s.close();

		    if (con != null)
		        con.close();

		    con = null;
		    s = null;
		    rs = null;
		}
		return msg;
	}

	private String shiftCalc(int h, int m) {

		if (h >= 6 && h <= 14)
		{
			if (h == 14) {
				if (m > 0)
					return "B";
			}
			return "A";
		}

		else if (h >= 14 && h <= 22) {
			if (h == 22) {
				if (m > 0)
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
		cal.add(Calendar.DATE, -day);
		return new Timestamp(cal.getTime().getTime());

	}

	private int getProductID(String Value) {

		return DB.getSQLValue(trx.getTrxName(),
				"SELECT M_Product_ID FROM M_Product WHERE upper(value)= upper('" + Value + "') ");

	}

	private String getLatestRun() {
		PreparedStatement pstmt=null;
		ResultSet rs =null;
		   String sql = "select  value,t_run_id from t_run " +
                " where t_run_id = (select max(t_run_id) from t_run where ad_org_id = 1000336 and isactive = 'Y' and movementdate >= '2026-07-01')"; 
		
		String s = "";
		try {
			pstmt = DB.prepareStatement(sql.toString(), trx.getTrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				s = rs.getString(1);
				T_Run_ID = rs.getInt(2);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs=null; pstmt=null;
		}
		return s;
	}

	private BigDecimal getProducedQty(String scheduleId) throws Exception  {
		BigDecimal producedQty = Env.ZERO;
		Statement NewS1= null;
		ResultSet rs1 = null;
		String sql1 = " select sum([Dosing Report].setQty) as SetQty " + " FROM  [VSCADA_2.2].dbo.[Dosing Report] "
				+ " inner join [VSCADA_2.2].dbo.FinishedBatch on [Dosing Report] .batchId =FinishedBatch.batchId "
				+ " where FinishedBatch.scheduleId =  " + scheduleId + " AND FinishedBatch.batchId >  " + latestRun
				+ " AND FinishedBatch.status in( " + "'Mixing Complete')" + "" + " ";

		try {
			NewS1 = con.createStatement();
			rs1 = NewS1.executeQuery(sql1);
			if (rs1.next()) {
				if (rs1.getBigDecimal(1) != null)
					producedQty = rs1.getBigDecimal(1);
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			rs1.close();
			NewS1.close();
			rs1=null;
			NewS1 = null;
			
		}

		return producedQty;
	}
}
