package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.MProject;
import org.compiere.util.Env;

public class MProjectExt extends MProject {

	public MProjectExt(Properties ctx, int C_Project_ID, String trxName) {
		super(ctx, C_Project_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MProjectExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public static final String COLUMNNAME_Progress = "Progress";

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

	/** Column name Duration by Shusmita */
	public static final String COLUMNNAME_Duration = "Duration";
	public static final String COLUMNNAME_ActualEndDate = "actualFinishDate";
	public static final String COLUMNNAME_ActualStartDate = "actualStartDate";

	public void setDuration(BigDecimal duration) {
		set_Value(COLUMNNAME_Duration, duration);
	}

	/**
	 * Get Duration
	 */
	public BigDecimal getDuration() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Duration);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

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

}
