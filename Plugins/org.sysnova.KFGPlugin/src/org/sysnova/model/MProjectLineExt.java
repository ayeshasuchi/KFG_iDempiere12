package org.sysnova.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import org.compiere.model.MProjectLine;
import org.compiere.util.DB;

public class MProjectLineExt extends MProjectLine{

	public MProjectLineExt(Properties ctx, int C_ProjectLine_ID, String trxName) {
		super(ctx, C_ProjectLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MProjectLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	//
	
	@Override
	protected boolean beforeSave (boolean newRecord)
	{
		super.beforeSave(newRecord);
		
		/**
		 * Rifat Added 15 June 2023
		 * Mail: Re: [Critical], ERP, Project Management Module, Critical Requirements, urgent meeting request
		 * Duplicate product entry needs to be restricted.
		 */
		if (getM_Product_ID() != 0)
		{
			String sql = "select m_product_id from  C_ProjectLine where C_ProjectTask_ID="+getC_ProjectTask_ID()
					+ " and m_product_id>0 and C_ProjectLine_ID!="+get_ID();
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) 
				{
					if(getM_Product_ID()==rs.getInt(1)) {
						log.saveError("Error:","  Duplicate product entry Not allow for this TaskLine");
						return false;
					}
				}
			} catch (SQLException e) {
				//log.log(Level.SEVERE, sql, e);
			}
			finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
			
		}//Rifat end
		
		return true;
	}
	
}
