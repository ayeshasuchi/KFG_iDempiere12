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
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.StringTokenizer;
import java.util.logging.Level;

import org.compiere.model.MRun;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.sysnova.model.MRunIngredient;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

/*
 * by ayesha @19Sep2023@ 
 *  allow wrong product code entry  
 */

public class GetGojariaBroilerData extends SvrProcess {

	private Connection con;
	private String latestRun;
	private String sql;
	Statement s;
	ResultSet rs_u;
	private ArrayList<String> runList = new ArrayList<String>();

	private String msg;
	int T_Run_ID = 0;
	/** Logger */
	private static CLogger s_log = CLogger.getCLogger(GetGojariaBroilerData.class);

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

		// Create a variable for the connection string.
		String connectionUrl = "jdbc:sqlserver://192.168.151.86:1433;" + "databaseName=VSCADA_2.2;";

		try {
			// Establish the connection.
			Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
			System.out.println("Driver okay");
			con = DriverManager.getConnection(connectionUrl, "sa", "sa123");// user,password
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
			System.out.println("Driver okay");
			con = DriverManager.getConnection(connectionUrl, "sa", "sa123");// user,password
			System.out.println("Connection Made");
		} finally {
			if (rs_u != null)
				try {
					rs_u.close();
				} catch (Exception e) {
				}
		}
	}

	/**
	 * The doIt method is where your process does its work
	 */
	@Override
	protected String doIt() throws Exception {

		int count = 0;
		int no = 0;
		runList.clear();
		String s1 = "";
		String s2 = "";
		T_Run_ID = 0;
		if (con == null) {
			return "Unable to conncet with sqlserver ";
		}
		latestRun = getLatestRun();
		if (latestRun == null || latestRun.equals("")) {
			latestRun = "1";
			no = Integer.parseInt(latestRun);
		} else {
			StringTokenizer t1 = new StringTokenizer(latestRun, ".");
			while (t1.hasMoreTokens()) {
				s1 = t1.nextToken();
				s2 = t1.nextToken();
			}
			no = Integer.parseInt(s1);
			count = Integer.parseInt(s2);

		}
		s = con.createStatement();

		sql = " ( SELECT finish.scheduleId FROM [VSCADA_2.2].dbo.FinishedBatch  as finish "
				+ " WHERE finish.scheduleId = " + no + " AND finish.status in( " + "'Mixing Complete')" + ""
				+ " AND finish.batchno > " + count + " GROUP BY finish.scheduleId )" + " union all "
				+ " ( SELECT finish.scheduleId FROM [VSCADA_2.2].dbo.FinishedBatch  as finish "
				+ " WHERE finish.scheduleId > " + no + " AND finish.status in( " + "'Mixing Complete')" + ""
				+ " GROUP BY finish.scheduleId )" + " ORDER BY finish.scheduleId";

		rs_u = s.executeQuery(sql);
		while (rs_u.next()) {
			runList.add(rs_u.getString(1));
		}
		s.close();
		s = null;
		rs_u = null;
		msg = "Total saved: = " + runList.size();
		String t_runID = "";
		int t_prodProduct = 0;
		String repeteProductID = "";
		String repeteConsumeID = "";
		Timestamp t_movemetdate = null;
		String t_movemetdate1 = null;
		BigDecimal t_prodQty = Env.ZERO;
		BigDecimal t_qnty = Env.ZERO;
		boolean isRunCreated = false;
		boolean isSave_Line = false;
		int lineCount = 10;
		String t_Shift = "";

		int t_consumeProduct = 0;
		// by ayesha @19Sep2023@
		String pcode = "";
		String ccode = "";
		// end
		BigDecimal t_consumeQty = Env.ZERO;
		MRun run = null;
		s = con.createStatement();
		destroy: for (String ID : runList) {
			boolean isParent = false;
			Boolean isCommit = true; // ====added on 13-11-2016 by shusmita

			sql = " select FinishedBatch.scheduleId,FinishedBatch.recipeid,round(SUM([Dosing Report].actQty),15) actqty "
					+ " ,max(FinishedBatch .dateTime) datetime,Material.[Material Code]"
					+ "  ,max(FinishedBatch.batchId) batchId" + " FROM [VSCADA_2.2].dbo.[Dosing Report] "
					+ " INNER JOIN [VSCADA_2.2].dbo.Material on Material .[Material Id]=[Dosing Report] .materialId"
					+ " inner join [VSCADA_2.2].dbo.FinishedBatch on [Dosing Report] .batchId =FinishedBatch.batchId  "
					+ " where FinishedBatch.batchId >  " + latestRun + " and FinishedBatch.scheduleId = " + ID
					+ " and status in( " + "'Mixing Complete')" + ""
					+ " GROUP BY FinishedBatch.scheduleId,FinishedBatch.recipeid,Material.[Material Code] " + " ";

			ResultSet rs = s.executeQuery(sql);
			int countRsData = 0;

			while (rs.next()) {

				// by ayesha @19Sep2023
				pcode = "";
				ccode = "";
				// end

				// Data Filter
				if (!isRunCreated) {
					t_runID = rs.getString(6);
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
					//Date move = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").parse(date);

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

						t_prodQty = getProducedQty(ID);

						if (t_prodQty.compareTo(Env.ZERO) == 1) {
							t_prodQty = t_prodQty.divide(new BigDecimal(1000), 10, BigDecimal.ROUND_HALF_UP);
						}

						isParent = true;
						run = new MRun(getCtx(), 0, get_TrxName());
						run.setM_Product_ID(t_prodProduct);
						run.setMovementDate(t_movemetdate);
						run.setDescription("PLC Repeat Production:");
						run.setProductionQty(t_prodQty);
						run.setValue(t_runID + "");
						run.setShift(t_Shift);
						run.setAD_Org_ID(1000049);
						run.setType("B"); // ==Added by shusmita on 03-01-2019

						run.setpcode(pcode); // added by ayesha @19sept2023@

						boolean isSave = run.save();
						if (!isSave) {
							isCommit = false; // ====added on 13-11-2016 by shusmita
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
						mRunIngredient.setDescription("Repeat Production Line: ");
						mRunIngredient.setM_Product_ID(t_consumeProduct);
						mRunIngredient.setMovementQty(t_consumeQty);
						mRunIngredient.setLine(lineCount);
						mRunIngredient.setAD_Org_ID(1000049);

						mRunIngredient.setpcode(ccode); // added by ayesha @19sept2023@

						isSave_Line = mRunIngredient.save();
						if (!isSave_Line) {
							System.out.println("Line of RUN:" + t_runID + " not saved");
							break;
						} else {
							lineCount += 10;
						}
					}

				} catch (Exception ee) {
					isCommit = false; // ====added on 13-11-2016 by shusmita
					String product = "";
					if (isParent)
						product = repeteProductID;
					else
						product = repeteConsumeID;

					System.out.println("RUN ID =" + t_runID + "Product = " + product);
					msg = "Product :" + product + " is not available for RUN :" + t_runID + " in ERP System!";
					ee.printStackTrace();
					this.rollback();
					break destroy;
				}
				countRsData++;
			}
			// Added by Shusmita to commit the data after each scheduler ID
			if (isRunCreated && isCommit != false) {
				this.commit();
			} else {
				if (countRsData > 0) {
					msg = " Rolled Back for Scheduler ID :" + ID;
					this.rollback();
					break destroy;
				}
			}
			// Reset for new RUN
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

	private String shiftCalc(int h, int m) {

		if (h >= 6 && h <= 14) // Fixed at 24-Mar-2012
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

		return DB.getSQLValue(get_TrxName(),
				"SELECT M_Product_ID FROM M_Product WHERE upper(value)= upper('" + Value + "') ");

	}

	private String getLatestRun() {
		String sql = "select  value,t_run_id from t_run "
				+ "where t_run_id = (select max(t_run_id) from t_run where ad_org_id = 1000049 and type = 'B' and isactive = 'Y' and movementdate > '2019-06-01') ";
		String s = "";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				s = rs.getString(1);
				T_Run_ID = rs.getInt(2);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return s;
	}

	private BigDecimal getProducedQty(String scheduleId) {
		BigDecimal producedQty = Env.ZERO;

		String sql1 = " select sum([Dosing Report].setQty) as SetQty " + " FROM  [VSCADA_2.2].dbo.[Dosing Report] "
				+ " inner join [VSCADA_2.2].dbo.FinishedBatch on [Dosing Report] .batchId =FinishedBatch.batchId "
				+ " where FinishedBatch.scheduleId =  " + scheduleId + " AND FinishedBatch.batchId >  " + latestRun
				+ " AND FinishedBatch.status in( " + "'Mixing Complete')" + "" + " ";

		try {
			Statement NewS1 = con.createStatement();
			ResultSet rs1 = NewS1.executeQuery(sql1);
			if (rs1.next()) {
				if (rs1.getBigDecimal(1) != null)
					producedQty = rs1.getBigDecimal(1);
			}
			rs1.close();
			NewS1.close();
			NewS1 = null;
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return producedQty;
	}
}