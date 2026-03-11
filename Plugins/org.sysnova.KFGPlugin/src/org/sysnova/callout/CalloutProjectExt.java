/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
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
package org.sysnova.callout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Properties;
import java.util.logging.Level;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.*;

/**
 * Project Callouts
 * 
 * @author Jorg Janke
 * @version $Id: CalloutProject.java,v 1.3 2006/07/30 00:51:04 jjanke Exp $
 */
public class CalloutProjectExt implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutProjectExt.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		// For C_ProjectTask
		if (tableName.equalsIgnoreCase("C_ProjectTask")) {

			if (columnName.equalsIgnoreCase("StartDate")) {
				if (value != null) {
					return startDate(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("Duration")) {
				if (value != null) {
					return duration(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("Progress")) {
				if (value != null) {
					return progress(ctx, WindowNo, mTab, mField, value);
				}
			}
		}

		// For C_ProjectLine
		if (tableName.equalsIgnoreCase("C_ProjectLine")) {

			if (columnName.equalsIgnoreCase("M_Product_ID")) {
				if (value != null) {
					return productUOM(ctx, WindowNo, mTab, mField, value);
				}
			}
		}

		return null;
	}

	// Added by Shusmita
	public String productUOM(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		Integer C_UOM_ID = new Integer(0);
		Integer M_Product_ID = (Integer) mTab.getValue("M_Product_ID");
		System.out.println(M_Product_ID);
		String sql1 = "select C_UOM_ID,M_Product_Id from M_Product where M_Product_Id=" + M_Product_ID;
		System.out.println(sql1);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {

				C_UOM_ID = rs.getInt(1);
				System.out.println(C_UOM_ID);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e1) {
			log.log(Level.SEVERE, sql1.toString(), e1);
		}
		mTab.setValue("C_UOM_ID", C_UOM_ID);
		return "";
	} // product uom

	// Added by Shusmita
	public String duration(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp EndDate = null;

		if (value != null) {
			Timestamp startDate = (Timestamp) mTab.getValue("StartDate");
			BigDecimal durationValue = (BigDecimal) mTab.getValue("Duration");
			// int duration=durationValue.intValue();
			long duration = durationValue.longValue(); // changed data type int to long
			if (startDate != null && duration > 0) {
				long duration1 = duration - 1; // changed data type int to long
				EndDate = new Timestamp(startDate.getTime() + (duration1 * 60 * 60 * 24 * 1000));
			}
		}
		mTab.setValue("EndDate", EndDate);
		return "";
	} // Duration

	// Added by Shusmita
	public String startDate(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp EndDate = null;

		if (value != null) {
			Timestamp startDate = (Timestamp) mTab.getValue("StartDate");
			BigDecimal durationValue = (BigDecimal) mTab.getValue("Duration");
			long duration = durationValue.longValue(); // changed data type int to long

			if (startDate != null && duration > 0) {
				long duration1 = duration - 1; // changed data type int to long
				EndDate = new Timestamp(startDate.getTime() + (duration1 * 60 * 60 * 24 * 1000));
			}
		}
		mTab.setValue("EndDate", EndDate);
		return "";
	} // startDate

	// Added by Shusmita
	public String progress(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		if (value != null) {
			BigDecimal progressValue = (BigDecimal) mTab.getValue("Progress");
			int progress = progressValue.intValue();
			if (progressValue.compareTo(Env.ZERO) < 0) {
				mTab.fireDataStatusEEvent("Progress value can not be negative.", "", false);
				mTab.setValue("Progress", Env.ZERO);
			} else if (progressValue.compareTo(Env.ONEHUNDRED) > 0) {
				mTab.fireDataStatusEEvent("Progress value can not be more than 100", "", false);
				mTab.setValue("Progress", Env.ZERO);
			}
		}
		return "";
	} // progress

	// Added by Shusmita
	public String actualFinishDate(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp finishDate = null;

		if (value != null) {
			Timestamp startDate = (Timestamp) mTab.getValue("actualStartDate");
			finishDate = (Timestamp) mTab.getValue("actualFinishDate");

			if (startDate != null) {
				if (finishDate.before(startDate)) {
					mTab.fireDataStatusEEvent("Actual Finish Date must be later than Actual Start Date", "", false);
					mTab.setValue("actualFinishDate", null);
				}

			}
		}
		// mTab.setValue("actualFinishDate",null);
		return "";
	}

	// Added by Shusmita
	public String actualStartDate(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp startDate = null;

		if (value != null) {
			startDate = (Timestamp) mTab.getValue("actualStartDate");
			Timestamp finishDate = (Timestamp) mTab.getValue("actualFinishDate");

			if (startDate != null) {
				if (startDate.after(finishDate)) {
					mTab.fireDataStatusEEvent("Actual Start Date must be earlier than Actual Finish Date", "", false);
					mTab.setValue("actualStartDate", null);
				}

			}
		}
		// mTab.setValue("actualStartDate",null);
		return "";
	}

	// ##################### End: T20 ####################

} // CalloutProject
