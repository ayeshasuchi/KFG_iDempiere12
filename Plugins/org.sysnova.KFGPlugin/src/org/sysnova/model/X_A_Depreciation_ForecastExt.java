package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.X_A_Depreciation_Forecast;

public class X_A_Depreciation_ForecastExt extends X_A_Depreciation_Forecast {

	public X_A_Depreciation_ForecastExt(Properties ctx, int A_Depreciation_Forecast_ID, String trxName) {
		super(ctx, A_Depreciation_Forecast_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public X_A_Depreciation_ForecastExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	/** Column name A_Asset_Group */
	public static final String COLUMNNAME_A_Asset_Group_ID = "A_Asset_Group_ID";
	/** Column name A_Asset_ID */
	public static final String COLUMNNAME_A_Asset_ID = "A_Asset_ID";

	/**
	 * Set A_Asset_Group_ID.
	 * 
	 * @param A_Asset_Group_ID
	 */
	public void setA_Asset_Group_ID(int A_Asset_Group_ID) {
		if (A_Asset_Group_ID < 1)
			set_Value(COLUMNNAME_A_Asset_Group_ID, null);
		else
			set_Value(COLUMNNAME_A_Asset_Group_ID, Integer.valueOf(A_Asset_Group_ID));
	}

	/**
	 * Get A_Asset_Group_ID.
	 * 
	 * @return A_Asset_Group_ID
	 */
	public int getA_Asset_Group_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_A_Asset_Group_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set A_Asset_ID.
	 * 
	 * @param A_Asset_ID
	 */
	public void setA_Asset_ID(int A_Asset_ID) {
		if (A_Asset_ID < 1)
			set_Value(COLUMNNAME_A_Asset_ID, null);
		else
			set_Value(COLUMNNAME_A_Asset_ID, Integer.valueOf(A_Asset_ID));
	}

	/**
	 * Get A_Asset_ID.
	 * 
	 * @return A_Asset_ID
	 */
	public int getA_Asset_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_A_Asset_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

}
