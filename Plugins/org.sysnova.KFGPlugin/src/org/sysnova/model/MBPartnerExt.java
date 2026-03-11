package org.sysnova.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.model.MBPartner;
import org.compiere.util.DB;
import org.compiere.util.Msg;

public class MBPartnerExt extends MBPartner {

	public MBPartnerExt(Properties ctx, int C_BPartner_ID, String trxName) {
		super(ctx, C_BPartner_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MBPartnerExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {
		super.beforeSave(newRecord);

		// ============ by ayesha for name change in bank account @07mar2024
		if (is_ValueChanged("Name")) {
			String sql1 = "Select coalesce(HR_Employee_ID,0) from HR_Employee where C_Bpartner_ID = "
					+ getC_BPartner_ID();
			int emp_ID = DB.getSQLValue(get_TrxName(), sql1);

			if (emp_ID > 0) { // employee
				sql1 = "Select coalesce(C_BP_BankAccount_ID,0) from C_BP_BankAccount where C_Bpartner_ID = "
						+ getC_BPartner_ID() + " and isActive ='Y' ";
				int C_BP_BankAccount_ID = DB.getSQLValue(get_TrxName(), sql1);
				if (C_BP_BankAccount_ID > 0) {
					// bank account exists
					String sql = " Update C_BP_BankAccount set A_Name = '" + getName() + "' "
							+ " where C_Bpartner_ID = " + getC_BPartner_ID();

					PreparedStatement pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
					int a = 0;
					try {
						a = pstmt1.executeUpdate();
					} catch (SQLException e) {
						log.saveError("Error", Msg.parseTranslation(getCtx(), "@NotUpdatedBank@:  @Name@"));
						return false;
					}

					if (a <= 0) {
						log.saveError("Error", Msg.parseTranslation(getCtx(), "@NotUpdatedBank@:  @Name@"));
						return false;
					}

				}
			}
		}
		// end

		// 07 dec 2024ayesha@ID autimation for Employee from Joining Date@
		System.out.println("getValue() " + getValue());
		if (newRecord) {
			if (isEmployee()) {

				if (getJoiningDate() == null) {
					log.saveError("Error", "Please provide Joining Date");
					return false;
				}

				if (getValue() != null) {
					// already exists
				} else {

					boolean isSaved = updateEmployeeID();
					if (!isSaved) {
						log.saveError("Error", errMessage);
						return false;
					}
				}
			}
		}
		// end
		return true;
	}

	//
	// ##################### Start: T20 ##################

	/**
	 * Muntasim 281208 Get BP_Discounts
	 * 
	 * @param reload reload
	 * @return breaks
	 */
	// Muntasim 281208
	/** BP_Discounts */
	private C_BP_Discounts[] bp_discounts = null;
	private MBpGrDiscounts[] bp_gr_discounts = null;

	public C_BP_Discounts[] getBP_Discounts(boolean reload) {
		if (bp_discounts != null && !reload) {
			set_TrxName(bp_discounts, get_TrxName());
			return bp_discounts;
		}

		String sql = "SELECT * FROM c_bp_discounts WHERE c_bpartner_id =?";
		System.out.println("MBPartner---getC_BPartner_ID()::" + getC_BPartner_ID() + "----sql" + sql);

		ArrayList<C_BP_Discounts> list = new ArrayList<C_BP_Discounts>();
		PreparedStatement pstmt = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			pstmt.setInt(1, getC_BPartner_ID());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
				list.add(new C_BP_Discounts(getCtx(), rs, get_TrxName()));
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		}
		try {
			if (pstmt != null)
				pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			pstmt = null;
		}
		bp_discounts = new C_BP_Discounts[list.size()];
		list.toArray(bp_discounts);
		return bp_discounts;
	} // BP_Discounts

	///////////////////////
	/**
	 * Muntasim 281208 Get BP_GroupDiscounts
	 * 
	 * @param reload reload
	 * @return breaks
	 */
	public MBpGrDiscounts[] getMBpGrDiscounts(boolean reload) {
		if (bp_gr_discounts != null && !reload) {
			set_TrxName(bp_gr_discounts, get_TrxName());
			return bp_gr_discounts;
		}

		String sql = "SELECT * FROM M_BP_GR_discounts WHERE C_BP_GROUP_ID =?";
		ArrayList<MBpGrDiscounts> list = new ArrayList<MBpGrDiscounts>();
		PreparedStatement pstmt = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			pstmt.setInt(1, getC_BP_Group_ID());

			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
				list.add(new MBpGrDiscounts(getCtx(), rs, get_TrxName()));
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		}
		try {
			if (pstmt != null)
				pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			pstmt = null;
		}
		bp_gr_discounts = new MBpGrDiscounts[list.size()];
		list.toArray(bp_gr_discounts);
		return bp_gr_discounts;
	} // BP Group Discount

	///////////////////////
	/**
	 * Muntasim Get BP_GroupDiscounts
	 * 
	 * @date 24 Dec 09
	 * @param reload reload
	 * @return breaks
	 */
	public MBpGrDiscounts[] getMBpGrDiscounts(boolean reload, Timestamp salesDate, int AD_Org_ID) {
		if (bp_gr_discounts != null && !reload) {
			set_TrxName(bp_gr_discounts, get_TrxName());
			return bp_gr_discounts;
		}

		String sql = " SELECT da.* " + " FROM " + "	M_BP_GR_discounts da "
				+ " join m_discountschema ds on(da.m_discountschema_id = ds.m_discountschema_id) " + " WHERE "
				+ "	da.C_BP_GROUP_ID =? " + "	AND ? BETWEEN da.ValidFrom AND da.ValidTo "
				+ "	AND da.ValidFrom is not null AND da.ValidTo is not null "
				+ "	AND (da.ad_org_id = 0 or da.ad_org_id = ?) " + "	AND ds.isactive = 'Y' " + " order by ds.serno ";

		ArrayList<MBpGrDiscounts> list = new ArrayList<MBpGrDiscounts>();
		PreparedStatement pstmt = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			pstmt.setInt(1, getC_BP_Group_ID());
			// pstmt.setInt (2, getC_BP_Group_ID());
			pstmt.setTimestamp(2, salesDate);
			pstmt.setInt(3, AD_Org_ID);

			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
				list.add(new MBpGrDiscounts(getCtx(), rs, get_TrxName()));
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		}
		try {
			if (pstmt != null)
				pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			pstmt = null;
		}
		bp_gr_discounts = new MBpGrDiscounts[list.size()];
		list.toArray(bp_gr_discounts);
		return bp_gr_discounts;
	} // BP Group Discount

	/**
	 * Muntasim Get BP_Discounts
	 * 
	 * @date 24 Dec 09
	 * @param reload reload
	 * @return breaks
	 */
	public C_BP_Discounts[] getBP_Discounts(boolean reload, Timestamp salesDate, int AD_Org_ID) {
		if (bp_discounts != null && !reload) {
			set_TrxName(bp_discounts, get_TrxName());
			return bp_discounts;
		}

		String sql = " SELECT da.* " + " FROM " + "	c_bp_discounts da "
				+ " join m_discountschema ds on(da.m_discountschema_id = ds.m_discountschema_id) " + " WHERE "
				+ "	da.c_bpartner_id =? " + "	AND ? BETWEEN da.ValidFrom AND da.ValidTo "
				+ "	AND da.ValidFrom is not null AND da.ValidTo is not null "
				+ "	AND (da.ad_org_id = 0 or da.ad_org_id = ?) " + "	AND ds.isactive = 'Y' " + " order by ds.serno ";

		System.out.println("MBPartner---getC_BPartner_ID()::" + getC_BPartner_ID() + "----sql" + sql);

		ArrayList<C_BP_Discounts> list = new ArrayList<C_BP_Discounts>();
		PreparedStatement pstmt = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			pstmt.setInt(1, getC_BPartner_ID());
			// pstmt.setInt (2, getC_BPartner_ID());
			pstmt.setTimestamp(2, salesDate);
			pstmt.setInt(3, AD_Org_ID);

			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
				list.add(new C_BP_Discounts(getCtx(), rs, get_TrxName()));
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		}
		try {
			if (pstmt != null)
				pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			pstmt = null;
		}
		bp_discounts = new C_BP_Discounts[list.size()];
		list.toArray(bp_discounts);
		return bp_discounts;
	} // BP_Discounts

	// ##################### End: T20 ####################

	// ayesha@ID autimation for Employee from Joining Date@
	String errMessage = "";

	private boolean updateEmployeeID() {
		try {
			String empID = "";
			SimpleDateFormat formatter11 = new SimpleDateFormat("yyMM");
			String date_s = formatter11.format(getJoiningDate());
			// System.out.println("date_s " + date_s);

			int existingVal = 0;

			String sql = "select max(substring(cb.value,5)::int) from c_bpartner cb where cb.isEmployee ='Y' and cb.value like '"
					+ date_s + "%' and (substring(cb.value,5)::int) <= 700 ";

			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					existingVal = rs.getInt(1);
				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}

			int next_sl = existingVal + 1;
			if (next_sl > 700) {
				errMessage = "ID should not greater than 700 for KFG.";
				return false;
			}
			String next_slNo_str = "001";
			if (existingVal > 0) {
				next_slNo_str = "" + next_sl;
			}

			String pre_zero = "";
			for (int i = 0; i < (3 - next_slNo_str.length()); i++) {
				pre_zero = "0" + pre_zero;
			}

			empID = date_s + pre_zero + next_slNo_str;
			setValue(empID);
		} catch (Exception e) {
			return false;
		}

		return true;

	}

	//
	public static final String COLUMNNAME_IsCommissionHeldUp = "IsCommissionHeldUp";

	/**
	 * Set 1099 Vendor.
	 * 
	 * @param IsCommissionHeldUp 1099 Vendor
	 */
	public void setIsCommissionHeldUp(boolean IsCommissionHeldUp) {
		set_Value(COLUMNNAME_IsCommissionHeldUp, Boolean.valueOf(IsCommissionHeldUp));
	}

	/**
	 * Get 1099 Vendor.
	 * 
	 * @return 1099 Vendor
	 */
	public boolean IsCommissionHeldUp() {
		Object oo = get_Value(COLUMNNAME_IsCommissionHeldUp);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	// @18nov2024 ayesha for Auto EmployeeID
	public static final String COLUMNNAME_JoiningDate = "JoiningDate";

	/**
	 * Set Joining Date.
	 * 
	 * @param JoiningDate Joining Date
	 */
	public void setJoiningDate(Timestamp JoiningDate) {
		set_Value(COLUMNNAME_JoiningDate, JoiningDate);
	}

	/**
	 * Get Joining Date.
	 * 
	 * @return Joining Date
	 */
	public Timestamp getJoiningDate() {
		return (Timestamp) get_Value(COLUMNNAME_JoiningDate);
	}

	public static final String COLUMNNAME_binno = "binno";

	public void setbinno(String binno) {
		set_Value(COLUMNNAME_binno, binno);
	}

	/**
	 * Get BIN No..
	 * 
	 * @return Partner Business Identification Number
	 */
	public String getbinno() {
		return (String) get_Value(COLUMNNAME_binno);
	}

}
