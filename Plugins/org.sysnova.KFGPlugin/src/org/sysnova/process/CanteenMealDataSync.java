/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                        *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
//##################### End: T20 ####################
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;


/** This file is for get and update data from server 9 to server 10 for canteen Meal
 *
 *  @author Md Rifatul Islam
 *
 * @Sysnova Information Systems Limited
 */

public class CanteenMealDataSync extends SvrProcess
{

	/**	Organization*/
	private int				m_AD_Org_ID = 0;
	private Timestamp p_DateAcct_From = null ;
	private Timestamp p_DateAcct_To = null;
	private final String URL = "jdbc:postgresql://172.16.253.10:5432/golocdb"; //10 server
	/**
	 *  Prepare - e.g., get Parameters.
	 */
	@Override
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (ProcessInfoParameter element : para) {
			String name = element.getParameterName();
			if (name.equals("DateFrom"))
			{
				p_DateAcct_From = (Timestamp)element.getParameter();
			}
			else if (name.equals("DateTo"))
			{
				p_DateAcct_To = (Timestamp)element.getParameter();
			}
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	}	//	prepare


	/**
	 *  Perrform process.
	 *  @return Message
	 *  @throws Exception
	 */
	@Override
	protected String doIt() throws Exception
	{
		Connection app_conn = null;
		ArrayList t_dataList = new ArrayList();
		try {
			app_conn = java.sql.DriverManager.getConnection(URL,"canteenuser","canteen321");
		}
		catch(Exception e) {
			if(app_conn != null)
				app_conn.close();
			try {
				app_conn = java.sql.DriverManager.getConnection(URL,"canteenuser","canteen321");
			}
			catch(Exception e1) {
				return "Connection Exception : "+e1.getStackTrace();
			}
		}
		
		if(app_conn==null){
			return "Not Connected with the golocdb database";
	    }
		java.sql.Statement stmt =null;
		java.sql.ResultSet rset =null;
		int MaxT_canteenmealentry_ID=0;
		String sql = "";
		try {
			sql = "select coalesce(MAX(t_canteenmealentry_ID),0)  from t_canteenmealentry where  date1::date between '"+p_DateAcct_From
					+ "' and '"+p_DateAcct_To
					+ "'";
			
			stmt = app_conn.createStatement();
			rset = stmt.executeQuery(sql);
			if(rset.next())
			{
				MaxT_canteenmealentry_ID = rset.getInt(1);	
			}
		}
		catch (Exception e) {
			// TODO: handle exception
		}
		finally {
			stmt.close();
			rset.close();
			stmt=null;
			rset=null;
		}
		app_conn.setAutoCommit(false);
		sql = " SELECT t.t_canteenmealentry_id, t.ad_client_id, t.ad_org_id, t.created, t.createdby, t.date1, t.description, t.help,"
				+ " t.hr_employee_id,t.isactive, e.name, t.t_canteenmealentry_uu, t.t_canteenvendor_id, t.updated, t.updatedby, "
				+ " tc.name, e.value as empid FROM t_canteenmealentry t"
				+ " join hr_employee e on (e.hr_employee_ID=t.hr_employee_ID) "
				+ " join t_canteenvendor tc on (tc.t_canteenvendor_ID=t.t_canteenvendor_ID)"
				+ " where date1 is not null  "
				+ " and t.isactive='Y' and t_canteenmealentry_ID>"+MaxT_canteenmealentry_ID
				+ " AND date1::date between '"+p_DateAcct_From+ "' and '"+p_DateAcct_To+"'"
				+ " order by t_canteenmealentry_ID "; // search
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		PreparedStatement ps =null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				
				String sqlremote = "INSERT INTO t_canteenmealentry (" +
					    "t_canteenmealentry_id, ad_client_id, ad_org_id, created, createdby, " +
					    "date1, description, help, hr_employee_id, isactive, name, " +
					    "t_canteenmealentry_uu, t_canteenvendor_id, updated, updatedby, " +
					    "vendor, empid, isimport) VALUES (?, ?, ?, current_timestamp, ?, ?, ?, ?, ?, ?, ?, ?, ?, current_timestamp, ?, ?, ?,?)";

					ps = app_conn.prepareStatement(sqlremote);
					ps.setInt(1, rs.getInt(1));
					ps.setInt(2, rs.getInt(2));
					ps.setInt(3, rs.getInt(3));
					ps.setInt(4, rs.getInt(5));
					ps.setTimestamp(5, rs.getTimestamp(6));
					ps.setString(6, rs.getString(7));  // Will automatically be NULL if getString returns null
					ps.setString(7, rs.getString(8));
					ps.setInt(8, rs.getInt(9));
					ps.setString(9, rs.getString(10));
					ps.setString(10, rs.getString(11));
					ps.setString(11, rs.getString(12));
					ps.setInt(12, rs.getInt(13));
					ps.setInt(13, rs.getInt(15));
					ps.setString(14, rs.getString(16));
					ps.setString(15, rs.getString(17));
					ps.setString(16, "N");

					ps.executeUpdate();
					ps.close();

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			if(ps != null) {
				ps.close();
			}
			rs = null;
			pstmt = null;
		}
		
		sql = "";
		try {
			sql = "SELECT t.t_canteenmealentry_id , t.printeddate  FROM t_canteenmealentry t where t.printeddate is not null and t.isimport ='N' ";
			
			stmt = app_conn.createStatement();
			rset = stmt.executeQuery(sql);
			while(rset.next())
			{
				int t_canteenmealentry_id=rset.getInt(1);	
				String sqlremote = "UPDATE t_canteenmealentry "
						+ " SET isimport = 'Y' "
						+ " WHERE t_canteenmealentry_id ="+t_canteenmealentry_id;

				ps = app_conn.prepareStatement(sqlremote);
				ps.executeUpdate();
				ps.close();	
				
				String sqlmain = "update t_canteenmealentry set printeddate='"+rset.getTimestamp(2)+"' where t_canteenmealentry_id="+t_canteenmealentry_id;
				DB.executeUpdate(sqlmain, get_TrxName());
				
			}
			app_conn.commit();
		}
		catch (Exception e) {
			// TODO: handle exception
		}
		finally {
			if(ps != null) {
				ps.close();
			}
			stmt.close();
			rset.close();
			stmt=null;
			rset=null;
		}
		return "Sync";
		
	}	//	doIt

}	//	AmortizationAdjustment