/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software, you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY, without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program, if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_KPIB_CompetencyScore
 *  @author Adempiere (generated) 
 *  @version Release 3.6.0LTS - $Id$ */
public class X_T_KPIB_CompetencyScore extends PO implements I_T_KPIB_CompetencyScore, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20190318L;

    /** Standard Constructor */
    public X_T_KPIB_CompetencyScore (Properties ctx, int T_KPIB_CompetencyScore_ID, String trxName)
    {
      super (ctx, T_KPIB_CompetencyScore_ID, trxName);
      /** if (T_KPIB_CompetencyScore_ID == 0)
        {
			setName (null);
			setT_KPIB_CompetencyScore_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_KPIB_CompetencyScore (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 3 - Client - Org 
      */
    protected int get_AccessLevel()
    {
      return accessLevel.intValue();
    }

    /** Load Meta Data */
    protected POInfo initPO (Properties ctx)
    {
      POInfo poi = POInfo.getPOInfo (ctx, Table_ID, get_TrxName());
      return poi;
    }

    public String toString()
    {
      StringBuffer sb = new StringBuffer ("X_T_KPIB_CompetencyScore[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set appraiserRating1.
		@param appraiserRating1 appraiserRating1	  */
	public void setappraiserRating1 (BigDecimal appraiserRating1)
	{
		set_Value (COLUMNNAME_appraiserRating1, appraiserRating1);
	}

	/** Get appraiserRating1.
		@return appraiserRating1	  */
	public BigDecimal getappraiserRating1 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_appraiserRating1);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set ApraiserComments.
		@param ApraiserComments ApraiserComments	  */
	public void setApraiserComments (String ApraiserComments)
	{
		set_Value (COLUMNNAME_ApraiserComments, ApraiserComments);
	}

	/** Get ApraiserComments.
		@return ApraiserComments	  */
	public String getApraiserComments () 
	{
		return (String)get_Value(COLUMNNAME_ApraiserComments);
	}

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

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

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName () 
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair() 
    {
        return new KeyNamePair(get_ID(), getName());
    }

	/** Set SelfComments.
		@param SelfComments SelfComments	  */
	public void setSelfComments (String SelfComments)
	{
		set_Value (COLUMNNAME_SelfComments, SelfComments);
	}

	/** Get SelfComments.
		@return SelfComments	  */
	public String getSelfComments () 
	{
		return (String)get_Value(COLUMNNAME_SelfComments);
	}

	/** Set selfRating1.
		@param selfRating1 selfRating1	  */
	public void setselfRating1 (BigDecimal selfRating1)
	{
		set_Value (COLUMNNAME_selfRating1, selfRating1);
	}

	/** Get selfRating1.
		@return selfRating1	  */
	public BigDecimal getselfRating1 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_selfRating1);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

 
	/** Set T_KPIB_Competence.
		@param T_KPIB_Competence_ID T_KPIB_Competence	  */
	public void setT_KPIB_Competence_ID (int T_KPIB_Competence_ID)
	{
		if (T_KPIB_Competence_ID < 1) 
			set_Value (COLUMNNAME_T_KPIB_Competence_ID, null);
		else 
			set_Value (COLUMNNAME_T_KPIB_Competence_ID, Integer.valueOf(T_KPIB_Competence_ID));
	}

	/** Get T_KPIB_Competence.
		@return T_KPIB_Competence	  */
	public int getT_KPIB_Competence_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_KPIB_Competence_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_KPIB_CompetencyScore.
		@param T_KPIB_CompetencyScore_ID T_KPIB_CompetencyScore	  */
	public void setT_KPIB_CompetencyScore_ID (int T_KPIB_CompetencyScore_ID)
	{
		if (T_KPIB_CompetencyScore_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_KPIB_CompetencyScore_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_KPIB_CompetencyScore_ID, Integer.valueOf(T_KPIB_CompetencyScore_ID));
	}

	/** Get T_KPIB_CompetencyScore.
		@return T_KPIB_CompetencyScore	  */
	public int getT_KPIB_CompetencyScore_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_KPIB_CompetencyScore_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

//	public I_T_KPIB_EmployeeScore getT_KPIB_EmployeeScore() throws RuntimeException
//    {
//		return (I_T_KPIB_EmployeeScore)MTable.get(getCtx(), I_T_KPIB_EmployeeScore.Table_Name)
//			.getPO(getT_KPIB_EmployeeScore_ID(), get_TrxName());	}

	/** Set T_KPIB_EmployeeScore.
		@param T_KPIB_EmployeeScore_ID T_KPIB_EmployeeScore	  */
//	public void setT_KPIB_EmployeeScore_ID (int T_KPIB_EmployeeScore_ID)
//	{
//		if (T_KPIB_EmployeeScore_ID < 1) 
//			set_Value (COLUMNNAME_T_KPIB_EmployeeScore_ID, null);
//		else 
//			set_Value (COLUMNNAME_T_KPIB_EmployeeScore_ID, Integer.valueOf(T_KPIB_EmployeeScore_ID));
//	}

	/** Get T_KPIB_EmployeeScore.
		@return T_KPIB_EmployeeScore	  */
//	public int getT_KPIB_EmployeeScore_ID () 
//	{
//		Integer ii = (Integer)get_Value(COLUMNNAME_T_KPIB_EmployeeScore_ID);
//		if (ii == null)
//			 return 0;
//		return ii.intValue();
//	}
	
	
	/** Set T_kpibehaviour_id.
	@param T_kpibehaviour_id T_KPIB_EmployeeScore	  */
	public void setT_kpibehaviour_id (int T_kpibehaviour_id)
	{
		if (T_kpibehaviour_id < 1) 
			set_Value (COLUMNNAME_t_kpibehaviour_id, null);
		else 
			set_Value (COLUMNNAME_t_kpibehaviour_id, Integer.valueOf(T_kpibehaviour_id));
	}
	
	/** Get T_kpibehaviour_id.
		@return T_kpibehaviour_id	  */
	public int getT_kpibehaviour_id () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_t_kpibehaviour_id);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
	
	//ayesha-101

	/** Set ReviewerComments.
		@param ReviewerComments ReviewerComments	  */
	public void setReviewerComments (String ReviewerComments)
	{
		set_Value (COLUMNNAME_ReviewerComments, ReviewerComments);
	}

	/** Get ReviewerComments.
		@return ReviewerComments	  */
	public String getReviewerComments () 
	{
		return (String)get_Value(COLUMNNAME_ReviewerComments);
	}

	/** Set ReviewerMark.
		@param ReviewerMark ReviewerMark	  */
	public void setReviewerMark (BigDecimal ReviewerMark)
	{
		set_Value (COLUMNNAME_ReviewerMark, ReviewerMark);
	}

	/** Get ReviewerMark.
		@return ReviewerMark	  */
	public BigDecimal getReviewerMark () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ReviewerMark);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}


	/** Set appraiserRating1.
		@param appraiserRating1 appraiserRating1	  */
	public void setReviewerRating (BigDecimal ReviewerRating)
	{
		set_Value (COLUMNNAME_ReviewerRating, ReviewerRating);
	}

	/** Get appraiserRating1.
		@return appraiserRating1	  */
	public BigDecimal getReviewerRating () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ReviewerRating);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}


	//end
}