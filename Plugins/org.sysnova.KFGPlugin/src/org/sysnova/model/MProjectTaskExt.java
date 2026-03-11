package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.MProjectPhase;
import org.compiere.model.MProjectTask;
import org.compiere.model.X_C_Project;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MProjectTaskExt extends MProjectTask {

	public MProjectTaskExt(Properties ctx, int C_ProjectTask_ID, String trxName) {
		super(ctx, C_ProjectTask_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MProjectTaskExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	// ##################### Start: T20 ##################

	// Added by Shusmita

	protected boolean beforeSave(boolean newRecord) {

		MProjectPhaseExt phase = new MProjectPhaseExt(getCtx(), getC_ProjectPhase_ID(), get_TrxName());

		MProjectExt project = new MProjectExt(getCtx(), phase.getC_Project_ID(), get_TrxName());
		Timestamp taskSDate = getStartDate();
		Timestamp taskEDate = getEndDate();
		Timestamp taskActualSDate = getActualStartDate();
		Timestamp taskActualEDate = getActualEndDate();
		BigDecimal Duration = getDuration();
		BigDecimal Progress = getProgress();
		int C_ProjectTask_ID = getC_ProjectTask_ID();
		int C_ProjectPhase_ID = getC_ProjectPhase_ID();
		Timestamp minTaskStartDate = null;
		Timestamp maxTaskEndDate = null;
		Timestamp minTaskActualStartDate = null;
		Timestamp maxTaskActualEndDate = null;
		Timestamp minPhaseStartDate = null;
		Timestamp maxPhaseEndDate = null;
		Timestamp minActualPhaseStartDate = null;
		Timestamp maxActualPhaseEndDate = null;
		BigDecimal existProgress = Env.ZERO;
		int existTotalTask = 0;
		BigDecimal existPhaseProgress = Env.ZERO;
		int existPhaseTotalTask = 0;
		BigDecimal totalPhaseProgress = Env.ZERO;

		if (taskSDate != null && !Duration.equals(Env.ZERO)) {

			// ============================================= Phase Entry
			// ===============================================

			String sql = "select min(StartDate),max(EndDate),sum(Progress),count(*),min(actualstartDate),max(actualFinishDate) from c_projecttask where c_projectphase_id="
					+ C_ProjectPhase_ID + " and c_projecttask_id <> " + C_ProjectTask_ID;
			System.out.println(sql);
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					minTaskStartDate = rs.getTimestamp(1);
					maxTaskEndDate = rs.getTimestamp(2);
					if (rs.getBigDecimal(3) != null) // added on 01 Dec 13
						existProgress = rs.getBigDecimal(3);
					existTotalTask = rs.getInt(4);
					minTaskActualStartDate = rs.getTimestamp(5);
					maxTaskActualEndDate = rs.getTimestamp(6);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}

			// =============== Added by Shusmita on 30-08-2014 ==============
			if (minTaskActualStartDate == null) {
				phase.setActualStartDate(taskActualSDate);
			} else {
				if (minTaskActualStartDate.compareTo(taskActualSDate) <= 0)
					phase.setActualStartDate(minTaskActualStartDate);
				else
					phase.setActualStartDate(taskActualSDate);
			}
			if (maxTaskActualEndDate == null) {
				phase.setActualEndDate(taskActualEDate);
			} else {
				if (maxTaskActualEndDate.compareTo(taskActualEDate) <= 0)
					phase.setActualEndDate(taskActualEDate);
				else
					phase.setActualEndDate(maxTaskActualEndDate);
			}

			// =============== End Shusmita ==============

			if (minTaskStartDate == null) {
				totalPhaseProgress = Progress;
				phase.setStartDate(taskSDate);
				phase.setEndDate(taskEDate);
				phase.setDuration(Duration);
				phase.setProgress(Progress);
				Boolean isSave = phase.save();
				if (!isSave)
					return false;
			} else {
				Boolean isSave = false;
				int comp = minTaskStartDate.compareTo(taskSDate);
				int totalTask = existTotalTask + 1;
				totalPhaseProgress = (existProgress.add(Progress)).divide(new BigDecimal(totalTask), 2,
						BigDecimal.ROUND_HALF_UP);
				phase.setProgress(totalPhaseProgress);
				if (minTaskStartDate.compareTo(taskSDate) <= 0) {
					phase.setStartDate(minTaskStartDate);
					// maxTaskEndDate == null || Added by Shusmita on 2019-09-23
					if (maxTaskEndDate == null || maxTaskEndDate.compareTo(taskEDate) <= 0) {
						long newDuration = ((taskEDate.getTime() - minTaskStartDate.getTime()) / (60 * 60 * 24 * 1000))
								+ 1;
						BigDecimal nDuration = new BigDecimal(newDuration);
						phase.setEndDate(taskEDate);
						phase.setDuration(nDuration);
					} else {
						long newDuration = ((maxTaskEndDate.getTime() - minTaskStartDate.getTime())
								/ (60 * 60 * 24 * 1000)) + 1;
						BigDecimal nDuration = new BigDecimal(newDuration);
						phase.setEndDate(maxTaskEndDate);
						phase.setDuration(nDuration);
					}
				} else {
					phase.setStartDate(taskSDate);
					// maxTaskEndDate == null || Added by Shusmita on 2019-09-23
					if (maxTaskEndDate == null || maxTaskEndDate.compareTo(taskEDate) <= 0) {
						long newDuration = ((taskEDate.getTime() - taskSDate.getTime()) / (60 * 60 * 24 * 1000)) + 1;
						BigDecimal nDuration = new BigDecimal(newDuration);
						phase.setEndDate(taskEDate);
						phase.setDuration(nDuration);
					} else {
						long newDuration = ((maxTaskEndDate.getTime() - taskSDate.getTime()) / (60 * 60 * 24 * 1000))
								+ 1;
						BigDecimal nDuration = new BigDecimal(newDuration);
						phase.setEndDate(maxTaskEndDate);
						phase.setDuration(nDuration);
					}
				}
				isSave = phase.save();
				if (!isSave)
					return false;
			}

			// ======================================== Project Entry
			// ================================

			String sql1 = "select min(t.StartDate),max(t.EndDate),min(t.actualstartDate),max(t.actualFinishDate) from c_projecttask t "
					+ "join c_projectphase p on (p.C_Projectphase_ID=t.C_ProjectPhase_ID) " + "where c_project_id="
					+ phase.getC_Project_ID() + " and c_projecttask_id <> " + C_ProjectTask_ID;
			System.out.println(sql1);

			try {
				PreparedStatement pstmt1 = DB.prepareStatement(sql1.toString(), null);
				ResultSet rs1 = pstmt1.executeQuery();
				while (rs1.next()) {
					minPhaseStartDate = rs1.getTimestamp(1);
					maxPhaseEndDate = rs1.getTimestamp(2);
					minActualPhaseStartDate = rs1.getTimestamp(3);
					maxActualPhaseEndDate = rs1.getTimestamp(4);
				}

				rs1.close();
				pstmt1.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql1.toString(), e);
			}

			// =============== Added by Shusmita on 30-08-2014 ==============
			if (minActualPhaseStartDate == null) {
				project.setActualStartDate(taskActualSDate);
			} else {
				if (minActualPhaseStartDate.compareTo(taskActualSDate) <= 0)
					project.setActualStartDate(minActualPhaseStartDate);
				else
					project.setActualStartDate(taskActualSDate);
			}
			if (maxActualPhaseEndDate == null) {
				project.setActualEndDate(taskActualEDate);
			} else {
				if (maxActualPhaseEndDate.compareTo(taskActualEDate) <= 0)
					project.setActualEndDate(taskActualEDate);
				else
					project.setActualEndDate(maxActualPhaseEndDate);
			}

			// =============== End Shusmita ==============

			if (minPhaseStartDate == null) {
				project.setDateContract(taskSDate);
				project.setDateFinish(taskEDate);
				project.setDuration(Duration);
				project.setProgress(Progress);
			} else {
				// ========================== Progress Field Entry of Project
				// ==========================================

				String sql2 = "select sum(p.Progress) ,count(p.*) from c_projectphase p  " + "where c_project_id="
						+ phase.getC_Project_ID() + " and c_projectphase_id <> " + C_ProjectPhase_ID;
				System.out.println(sql2);
				try {
					PreparedStatement pstmt2 = DB.prepareStatement(sql2.toString(), null);
					ResultSet rs2 = pstmt2.executeQuery();
					while (rs2.next()) {
						if (rs2.getBigDecimal(1) != null) // added on 01 Dec 13
							existPhaseProgress = rs2.getBigDecimal(1);
						existPhaseTotalTask = rs2.getInt(2);
					}
					rs2.close();
					pstmt2.close();
				} catch (SQLException e) {
					log.log(Level.SEVERE, sql2.toString(), e);
				}

				int totalProjectTask = existPhaseTotalTask + 1;
				BigDecimal totalProjectProgress = (existPhaseProgress.add(totalPhaseProgress))
						.divide(new BigDecimal(totalProjectTask), 2, BigDecimal.ROUND_HALF_UP);
				project.setProgress(totalProjectProgress);

				// ============================== End Progress Field Entry of Project
				// =============================================

				if (minPhaseStartDate.compareTo(taskSDate) <= 0) {
					project.setDateContract(minPhaseStartDate);
					// maxPhaseEndDate == null || Added by Shusmita on 2019-09-23
					if (maxPhaseEndDate == null || maxPhaseEndDate.compareTo(taskEDate) <= 0) {
						long newDuration = ((taskEDate.getTime() - minPhaseStartDate.getTime()) / (60 * 60 * 24 * 1000))
								+ 1;
						BigDecimal nDuration = new BigDecimal(newDuration);
						project.setDateFinish(taskEDate);
						project.setDuration(nDuration);
					} else {
						long newDuration = ((maxPhaseEndDate.getTime() - minPhaseStartDate.getTime())
								/ (60 * 60 * 24 * 1000)) + 1;
						BigDecimal nDuration = new BigDecimal(newDuration);
						project.setDateFinish(maxPhaseEndDate);
						project.setDuration(nDuration);
					}
				} else {
					project.setDateContract(taskSDate);
					// maxPhaseEndDate == null || Added by Shusmita on 2019-09-23
					if (maxPhaseEndDate == null || maxPhaseEndDate.compareTo(taskEDate) <= 0) {
						long newDuration = ((taskEDate.getTime() - taskSDate.getTime()) / (60 * 60 * 24 * 1000)) + 1;
						BigDecimal nDuration = new BigDecimal(newDuration);
						project.setDateFinish(taskEDate);
						project.setDuration(nDuration);
					} else {
						long newDuration = ((maxPhaseEndDate.getTime() - taskSDate.getTime()) / (60 * 60 * 24 * 1000))
								+ 1;
						BigDecimal nDuration = new BigDecimal(newDuration);
						project.setDateFinish(maxPhaseEndDate);
						project.setDuration(nDuration);
					}
				}
			}
			Boolean isSaveProject = project.save();
			if (!isSaveProject)
				return false;
			// ============================= End Project Entry
			// ======================================

		}

		return super.beforeSave(newRecord);
	}

	// Added by Shusmita

	protected boolean beforeDelete() {

		int C_ProjectTask_ID = getC_ProjectTask_ID();
		int C_ProjectPhase_ID = getC_ProjectPhase_ID();
		Timestamp minTaskStartDate = null;
		Timestamp maxTaskEndDate = null;
		Timestamp minPhaseStartDate = null;
		Timestamp maxPhaseEndDate = null;
		BigDecimal nProjectDuration = Env.ZERO;
		BigDecimal nPDuration = Env.ZERO;
		BigDecimal existProgress = Env.ZERO;
		int existTotalTask = 0;
		BigDecimal existPhaseProgress = Env.ZERO;
		int existPhaseTotalTask = 0;
		BigDecimal nPhaseProgress = Env.ZERO;
		BigDecimal nProjectProgress = Env.ZERO;

		// X_C_ProjectPhase phase=new
		// X_C_ProjectPhase(Line.getCtx(),Line.getC_ProjectPhase_ID(),Line.get_TrxName());
		MProjectPhaseExt phase = new MProjectPhaseExt(getCtx(), getC_ProjectPhase_ID(), get_TrxName());

		MProjectExt project = new MProjectExt(getCtx(), phase.getC_Project_ID(), get_TrxName());

		// ======================== Validation to delete all task line before delete
		// task ====================================

		String sql2 = "select t.c_projecttask_id from c_projectline t  "
				+ "join c_projecttask p on (p.c_projecttask_ID=t.c_projecttask_ID)  " + "where t.c_projecttask_id="
				+ C_ProjectTask_ID;

		System.out.println(sql2);

		try {
			PreparedStatement pstmt2 = DB.prepareStatement(sql2.toString(), null);
			ResultSet rs2 = pstmt2.executeQuery();
			while (rs2.next()) {
				System.out.println("First delete all task line of this task ");
				return false;
			}

			rs2.close();
			pstmt2.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql2.toString(), e);
		}

		// ==================================== Update Phase before delete
		// ====================================================

		String sql = "select min(StartDate),max(EndDate),sum(Progress),count(*) from c_projecttask where c_projectphase_id="
				+ C_ProjectPhase_ID + " and c_projecttask_id <> " + C_ProjectTask_ID;
		System.out.println(sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				minTaskStartDate = rs.getTimestamp(1);
				maxTaskEndDate = rs.getTimestamp(2);
				if (rs.getBigDecimal(3) != null) // added on 01 Dec 13
					existProgress = rs.getBigDecimal(3);
				existTotalTask = rs.getInt(4);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		if (minTaskStartDate != null) {
			long newPhaseDuration = ((maxTaskEndDate.getTime() - minTaskStartDate.getTime()) / (60 * 60 * 24 * 1000))
					+ 1;
			nPDuration = new BigDecimal(newPhaseDuration);
			if (existTotalTask != 0) // added on 01 Dec 13
				nPhaseProgress = existProgress.divide(new BigDecimal(existTotalTask), 2, BigDecimal.ROUND_HALF_UP);
		}

		phase.setStartDate(minTaskStartDate);
		phase.setEndDate(maxTaskEndDate);
		phase.setDuration(nPDuration);
		phase.setProgress(nPhaseProgress);
		Boolean isSave = phase.save();
		if (!isSave)
			return false;

		// ==================================== Update Project before delete
		// ====================================================

		String sql1 = "select min(t.StartDate),max(t.EndDate) from c_projecttask t "
				+ "join c_projectphase p on (p.C_Projectphase_ID=t.C_ProjectPhase_ID) " + "where c_project_id="
				+ phase.getC_Project_ID() + " and c_projecttask_id <> " + C_ProjectTask_ID;
		System.out.println(sql1);

		try {
			PreparedStatement pstmt1 = DB.prepareStatement(sql1.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next()) {
				minPhaseStartDate = rs1.getTimestamp(1);
				maxPhaseEndDate = rs1.getTimestamp(2);
			}

			rs1.close();
			pstmt1.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		if (minPhaseStartDate != null) {
			long newDuration = ((maxPhaseEndDate.getTime() - minPhaseStartDate.getTime()) / (60 * 60 * 24 * 1000)) + 1;
			nProjectDuration = new BigDecimal(newDuration);

			// ============================== Update Progress Field in project
			// =====================================

			String sql3 = "select sum(p.Progress),count(p.*) from c_projectphase p  " + "where c_project_id="
					+ phase.getC_Project_ID() + " and c_projectphase_id <> " + C_ProjectPhase_ID;
			System.out.println(sql3);
			try {
				PreparedStatement pstmt3 = DB.prepareStatement(sql3.toString(), null);
				ResultSet rs3 = pstmt3.executeQuery();
				while (rs3.next()) {
					if (rs3.getBigDecimal(1) != null) // added on 01 Dec 13
						existPhaseProgress = rs3.getBigDecimal(1);
					existPhaseTotalTask = rs3.getInt(2);
				}
				rs3.close();
				pstmt3.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql3.toString(), e);
			}

			int totalProjectTask = existPhaseTotalTask + 1;
			nProjectProgress = (existPhaseProgress.add(nPhaseProgress)).divide(new BigDecimal(totalProjectTask), 2,
					BigDecimal.ROUND_HALF_UP);

			// =========================== End Update Progress Field of Project
			// ===============================
		}

		project.setDateContract(minPhaseStartDate);
		project.setDateFinish(maxPhaseEndDate);
		project.setDuration(nProjectDuration);
		project.setProgress(nProjectProgress);
		Boolean isSaveProject = project.save();
		if (!isSaveProject)
			return false;

		return beforeDelete();
	}

	protected boolean afterSave(boolean newRecord, boolean success) {
		return afterSave(newRecord, success);
	}

	// ##################### End: T20 ####################

	// Shusmita
	/** Column name EndDate */
	public static final String COLUMNNAME_EndDate = "EndDate";

	/** Column name EndDate */
	public static final String COLUMNNAME_StartDate = "StartDate";

	/** Column name Duration */
	public static final String COLUMNNAME_Duration = "Duration";
	public static final String COLUMNNAME_Progress = "Progress";

	// ================== Added by Shusmita on 30-08-14==================
	/** Column name ActualEndDate */
	public static final String COLUMNNAME_ActualEndDate = "actualFinishDate";

	/** Column name ActualStartDate */
	public static final String COLUMNNAME_ActualStartDate = "actualStartDate";

	// ========================= End ================================
	// ##################### End: T20 ####################
	/**
	 * Rifat added 19 Jun 2023 Mail: Re: Fwd: [Critical], ERP, Project Management
	 * Module, Critical Requirements, urgent meeting request
	 */
	/** Column name CreateTaskLine */
	public static final String COLUMNNAME_CreateTaskLine = "CreateTaskLine";

	/** Column name FileName */
	public static final String COLUMNNAME_FileName = "FileName";

	// rifat end
	// Added by Shusmita
	/**
	 * Set End Date.
	 * 
	 * @param EndDate Last effective date (inclusive)
	 */
	public void setEndDate(Timestamp EndDate) {
		set_Value(COLUMNNAME_EndDate, EndDate);
	}

	/**
	 * Get Start Date.
	 * 
	 * @return Last effective date (inclusive)
	 */
	public Timestamp getStartDate() {
		return (Timestamp) get_Value(COLUMNNAME_StartDate);
	}

	/**
	 * Set Start Date.
	 * 
	 * @param EndDate Last effective date (inclusive)
	 */
	public void setStartDate(Timestamp StartDate) {
		set_Value(COLUMNNAME_StartDate, StartDate);
	}

	/**
	 * Get End Date.
	 * 
	 * @return Last effective date (inclusive)
	 */
	public Timestamp getEndDate() {
		return (Timestamp) get_Value(COLUMNNAME_EndDate);
	}

	public void setDuration(BigDecimal duration) {
		set_Value(COLUMNNAME_Duration, duration);
	}

	/**
	 * Get duration
	 * 
	 * @return duration for this project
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

	// Shusmita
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
	// ##################### End: T20 ####################
	/**
	 * Rifat added 19 Jun 2023 Mail: Re: Fwd: [Critical], ERP, Project Management
	 * Module, Critical Requirements, urgent meeting request
	 */
	/**
	 * Set File Name.
	 * 
	 * @param FileName Name of the local file or URL
	 */
	public void setFileName(String FileName) {
		set_Value(COLUMNNAME_FileName, FileName);
	}

	/**
	 * Get File Name.
	 * 
	 * @return Name of the local file or URL
	 */
	public String getFileName() {
		return (String) get_Value(COLUMNNAME_FileName);
	}

	/**
	 * Set Create Task Line.
	 * 
	 * @param CreateTaskLine Create Task Line
	 */
	public void setCreateTaskLine(String CreateTaskLine) {
		set_Value(COLUMNNAME_CreateTaskLine, CreateTaskLine);
	}

	/**
	 * Get Create Task Line.
	 * 
	 * @return Create Task Line
	 */
	public String getCreateTaskLine() {
		return (String) get_Value(COLUMNNAME_CreateTaskLine);
	}
	// rifat end
}
