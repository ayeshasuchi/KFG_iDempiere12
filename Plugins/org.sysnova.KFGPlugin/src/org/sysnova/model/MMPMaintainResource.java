package org.compiere.model;

import java.sql.ResultSet;
import java.util.Properties;

public class MMPMaintainResource extends X_MP_Maintain_Resource{

	public MMPMaintainResource(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public MMPMaintainResource(Properties ctx, int MP_Maintain_Resource_ID,
			String trxName) {
		super(ctx, MP_Maintain_Resource_ID, trxName);
		// TODO Auto-generated constructor stub
	}

}
