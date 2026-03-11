package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MRequisition;
import org.compiere.model.MRequisitionLine;

public class MRequisitionLineExt extends MRequisitionLine{

	public MRequisitionLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	public MRequisitionLineExt(Properties ctx, int M_RequisitionLine_ID, String trxName) {
		super(ctx, M_RequisitionLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	public MRequisitionLineExt(MRequisition req) {
		super(req);
		// TODO Auto-generated constructor stub
	}
	
	
    /** Column name Help */
    public static final String COLUMNNAME_Help = "Help";
 	
    /** Column name HR_Employee_Function_ID */
    public static final String COLUMNNAME_HR_Employee_Function_ID = "HR_Employee_Function_ID";
 
    /** Column name User1_ID */
    public static final String COLUMNNAME_User1_ID = "User1_ID";

	/*
	 * by ayesha @16Aug2023
	 */

	/** Set Comment/Help.
		@param Help 
		Comment or Hint
	  */
	public void setHelp (String Help)
	{
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
	}
	
 	/** Set HR_Employee_Function_ID.
		@param HR_Employee_Function_ID HR_Employee_Function_ID	  */
	public void setHR_Employee_Function_ID (int HR_Employee_Function_ID)
	{
		if (HR_Employee_Function_ID < 1) 
			set_Value (COLUMNNAME_HR_Employee_Function_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Employee_Function_ID, Integer.valueOf(HR_Employee_Function_ID));
	}

	/** Get HR_Employee_Function_ID.
		@return HR_Employee_Function_ID	  */
	public int getHR_Employee_Function_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_Function_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	

	/** Set User Element List 1.
		@param User1_ID 
		User defined list element #1
	  */
	public void setUser1_ID (int User1_ID)
	{
		if (User1_ID < 1) 
			set_Value (COLUMNNAME_User1_ID, null);
		else 
			set_Value (COLUMNNAME_User1_ID, Integer.valueOf(User1_ID));
	}

	/** Get User Element List 1.
		@return User defined list element #1
	  */
	public int getUser1_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_User1_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//end
}
