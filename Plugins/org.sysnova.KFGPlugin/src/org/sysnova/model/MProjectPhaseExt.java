package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.MProjectPhase;
import org.compiere.model.X_C_Project;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MProjectPhaseExt extends MProjectPhase {

	public MProjectPhaseExt(Properties ctx, int C_ProjectPhase_ID, String trxName) {
		super(ctx, C_ProjectPhase_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MProjectPhaseExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	//
	// ##################### Start: T20 ##################
	// Method Added by Shusmita

	protected boolean beforeSave(boolean newRecord) {
		return super.beforeSave(newRecord);
	}

	@Override
	protected boolean beforeDelete() {
		int C_ProjectPhase_ID = getC_ProjectPhase_ID();
		int C_Projecttask_id = 0;

		// ======================== Validation to delete all task before delete phase
		// ===============================

		String sql = "select c_projecttask_id from c_projecttask t "
				+ "join c_projectphase p on (p.C_Projectphase_ID=t.C_ProjectPhase_ID) " + "where t.c_projectphase_id="
				+ C_ProjectPhase_ID;

		System.out.println(sql);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				C_Projecttask_id = rs.getInt(1);
				System.out.println("First delete all task of this phase ");
				return false;
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		// =========================== Update Progress Field in project before delete
		// phase ==========================

		MProjectExt project = new MProjectExt(getCtx(), getC_Project_ID(), get_TrxName());
		BigDecimal existProjectProgress = Env.ZERO;
		int existProjectTotalTask = 0;
		BigDecimal nProjectProgress = Env.ZERO;

		String sql1 = "select sum(p.Progress),count(p.*) from c_projectphase p  " + "where c_project_id="
				+ getC_Project_ID() + " and c_projectphase_id <> " + C_ProjectPhase_ID;
		System.out.println(sql1);
		try {
			PreparedStatement pstmt1 = DB.prepareStatement(sql1.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next()) {
				if (rs1.getBigDecimal(1) != null) // added on 01 Dec 13
					existProjectProgress = rs1.getBigDecimal(1);
				existProjectTotalTask = rs1.getInt(2);
			}
			rs1.close();
			pstmt1.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql1.toString(), e);
		}

		if (existProjectTotalTask != 0) // added on 01 Dec 13
			nProjectProgress = existProjectProgress.divide(new BigDecimal(existProjectTotalTask), 2,
					BigDecimal.ROUND_HALF_UP);
		project.setProgress(nProjectProgress);
		Boolean isSaveProject = project.save();
		if (!isSaveProject)
			return false;

		// ======================== End Update Progress Field of Project before delete
		// phase ==========================

		return super.beforeDelete();
	}

	// ##################### END: T20 ##################

	/** Column name Duration */
	public static final String COLUMNNAME_Duration = "Duration";
 	/** Column name Progress */
	public static final String COLUMNNAME_Progress = "Progress";

 
	// ================== Added by Shusmita on 30-08-14==================
	/** Column name ActualEndDate */
	public static final String COLUMNNAME_ActualEndDate = "actualFinishDate";

	 
	/** Column name ActualStartDate */
	public static final String COLUMNNAME_ActualStartDate = "actualStartDate";

	/**
	 * Set Duration by Shusmita
	 */
	public void setDuration(BigDecimal duration) {
		set_Value(COLUMNNAME_Duration, duration);
	}

	/**
	 * Get Duration by Shusmita
	 */
	public BigDecimal getDuration() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Duration);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	public void setProgress(BigDecimal Progress) {
		set_Value(COLUMNNAME_Progress, Progress);
	}

	/**
	 * Get Progress Amount.
	 * 
	 * @return Progress amount for this project
	 */
	public BigDecimal getProgress() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Progress);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	// ============================ Added by Shusmta on 30-08-14
	// =========================
	/**
	 * Set Actual End Date.
	 * 
	 * @param EndDate Last effective date (inclusive)
	 */
	public void setActualEndDate(Timestamp EndDate) {
		set_Value(COLUMNNAME_ActualEndDate, EndDate);
	}

	/**
	 * Get Actual End Date.
	 * 
	 * @return Last effective date (inclusive)
	 */
	public Timestamp getActualEndDate() {
		return (Timestamp) get_Value(COLUMNNAME_ActualEndDate);
	}

	public Timestamp getActualStartDate() {
		return (Timestamp) get_Value(COLUMNNAME_ActualStartDate);
	}

	/**
	 * Set Actual Start Date.
	 * 
	 * @param EndDate Last effective date (inclusive)
	 */
	public void setActualStartDate(Timestamp StartDate) {
		set_Value(COLUMNNAME_ActualStartDate, StartDate);
	}

	// ================================== End
	// ================================================
}
