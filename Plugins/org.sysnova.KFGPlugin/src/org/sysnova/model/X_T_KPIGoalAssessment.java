/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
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
/** Generated Model - DO NOT CHANGE */
package org.compiere.model;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_KPIGoalAssessment
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_KPIGoalAssessment extends PO implements I_T_KPIGoalAssessment, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_KPIGoalAssessment (Properties ctx, int T_KPIGoalAssessment_ID, String trxName)
    {
      super (ctx, T_KPIGoalAssessment_ID, trxName);
      /** if (T_KPIGoalAssessment_ID == 0)
        {
			setCriteria (null);
			setName (null);
			setTarget (null);
			setT_KPIGoalAssessment_ID (0);
			setValue (null);
			setWeight (Env.ZERO);
        } */
    }

    /** Load Constructor */
    public X_T_KPIGoalAssessment (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_KPIGoalAssessment[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set ApraiserComments.
		@param ApraiserComments ApraiserComments	  */
	public void setApraiserComments (String ApraiserComments)
	{

		if (ApraiserComments != null && ApraiserComments.length() > 500)
		{
			log.warning("Length > 500 - truncated");
			ApraiserComments = ApraiserComments.substring(0, 500);
		}
		set_Value (COLUMNNAME_ApraiserComments, ApraiserComments);
	}

	/** Get ApraiserComments.
		@return ApraiserComments	  */
	public String getApraiserComments () 
	{
		return (String)get_Value(COLUMNNAME_ApraiserComments);
	}

	/** Set ApraiserComments_1.
		@param ApraiserComments_1 ApraiserComments_1	  */
	public void setApraiserComments_1 (String ApraiserComments_1)
	{

		if (ApraiserComments_1 != null && ApraiserComments_1.length() > 500)
		{
			log.warning("Length > 500 - truncated");
			ApraiserComments_1 = ApraiserComments_1.substring(0, 500);
		}
		set_Value (COLUMNNAME_ApraiserComments_1, ApraiserComments_1);
	}

	/** Get ApraiserComments_1.
		@return ApraiserComments_1	  */
	public String getApraiserComments_1 () 
	{
		return (String)get_Value(COLUMNNAME_ApraiserComments_1);
	}

	/** ApraiserRating AD_Reference_ID=1000066 */
	public static final int APRAISERRATING_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APRAISERRATING_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APRAISERRATING_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APRAISERRATING_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String APRAISERRATING_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String APRAISERRATING_AEqFarExceedsExpectationsFEE = "5";
	/** Set ApraiserRating.
		@param ApraiserRating ApraiserRating	  */
	public void setApraiserRating (String ApraiserRating)
	{

		if (ApraiserRating == null || ApraiserRating.equals("0") || ApraiserRating.equals("1") || ApraiserRating.equals("2") || ApraiserRating.equals("3") || ApraiserRating.equals("4") || ApraiserRating.equals("5")); else throw new IllegalArgumentException ("ApraiserRating Invalid value - " + ApraiserRating + " - Reference_ID=1000066 - 1 - 2 - 3 - 4 - 5");
		if (ApraiserRating != null && ApraiserRating.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			ApraiserRating = ApraiserRating.substring(0, 3);
		}
		set_Value (COLUMNNAME_ApraiserRating, ApraiserRating);
	}

	/** Get ApraiserRating.
		@return ApraiserRating	  */
	public String getApraiserRating () 
	{
		return (String)get_Value(COLUMNNAME_ApraiserRating);
	}

	/** ApraiserRating_1 AD_Reference_ID=1000066 */
	public static final int APRAISERRATING_1_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APRAISERRATING_1_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APRAISERRATING_1_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APRAISERRATING_1_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String APRAISERRATING_1_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String APRAISERRATING_1_AEqFarExceedsExpectationsFEE = "5";
	/** Set ApraiserRating_1.
		@param ApraiserRating_1 ApraiserRating_1	  */
	public void setApraiserRating_1 (String ApraiserRating_1)
	{

		if (ApraiserRating_1 == null || ApraiserRating_1.equals("0") || ApraiserRating_1.equals("1") || ApraiserRating_1.equals("2") || ApraiserRating_1.equals("3") || ApraiserRating_1.equals("4") || ApraiserRating_1.equals("5")); else throw new IllegalArgumentException ("ApraiserRating_1 Invalid value - " + ApraiserRating_1 + " - Reference_ID=1000066 - 1 - 2 - 3 - 4 - 5");
		if (ApraiserRating_1 != null && ApraiserRating_1.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			ApraiserRating_1 = ApraiserRating_1.substring(0, 3);
		}
		set_Value (COLUMNNAME_ApraiserRating_1, ApraiserRating_1);
	}

	/** Get ApraiserRating_1.
		@return ApraiserRating_1	  */
	public String getApraiserRating_1 () 
	{
		return (String)get_Value(COLUMNNAME_ApraiserRating_1);
	}

	/** Set Criteria.
		@param Criteria Criteria	  */
	public void setCriteria (String Criteria)
	{
		if (Criteria == null)
			throw new IllegalArgumentException ("Criteria is mandatory.");

		if (Criteria.length() > 300)
		{
			log.warning("Length > 300 - truncated");
			Criteria = Criteria.substring(0, 300);
		}
		set_Value (COLUMNNAME_Criteria, Criteria);
	}

	/** Get Criteria.
		@return Criteria	  */
	public String getCriteria () 
	{
		return (String)get_Value(COLUMNNAME_Criteria);
	}

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{

		if (Description != null && Description.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			Description = Description.substring(0, 255);
		}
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

		if (Help != null && Help.length() > 2000)
		{
			log.warning("Length > 2000 - truncated");
			Help = Help.substring(0, 2000);
		}
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
	}

	/** Set IsRatingAllow.
		@param IsRatingAllow IsRatingAllow	  */
	public void setIsRatingAllow (boolean IsRatingAllow)
	{
		set_Value (COLUMNNAME_IsRatingAllow, Boolean.valueOf(IsRatingAllow));
	}

	/** Get IsRatingAllow.
		@return IsRatingAllow	  */
	public boolean isRatingAllow () 
	{
		Object oo = get_Value(COLUMNNAME_IsRatingAllow);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Mark.
		@param Mark Mark	  */
	public void setMark (BigDecimal Mark)
	{
		set_Value (COLUMNNAME_Mark, Mark);
	}

	/** Get Mark.
		@return Mark	  */
	public BigDecimal getMark () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Mark);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Mark_1.
		@param Mark_1 Mark_1	  */
	public void setMark_1 (BigDecimal Mark_1)
	{
		set_Value (COLUMNNAME_Mark_1, Mark_1);
	}

	/** Get Mark_1.
		@return Mark_1	  */
	public BigDecimal getMark_1 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Mark_1);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		if (Name == null)
			throw new IllegalArgumentException ("Name is mandatory.");

		if (Name.length() > 250)
		{
			log.warning("Length > 250 - truncated");
			Name = Name.substring(0, 250);
		}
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

		if (SelfComments != null && SelfComments.length() > 500)
		{
			log.warning("Length > 500 - truncated");
			SelfComments = SelfComments.substring(0, 500);
		}
		set_Value (COLUMNNAME_SelfComments, SelfComments);
	}

	/** Get SelfComments.
		@return SelfComments	  */
	public String getSelfComments () 
	{
		return (String)get_Value(COLUMNNAME_SelfComments);
	}

	/** Set SelfComments_1.
		@param SelfComments_1 SelfComments_1	  */
	public void setSelfComments_1 (String SelfComments_1)
	{

		if (SelfComments_1 != null && SelfComments_1.length() > 500)
		{
			log.warning("Length > 500 - truncated");
			SelfComments_1 = SelfComments_1.substring(0, 500);
		}
		set_Value (COLUMNNAME_SelfComments_1, SelfComments_1);
	}

	/** Get SelfComments_1.
		@return SelfComments_1	  */
	public String getSelfComments_1 () 
	{
		return (String)get_Value(COLUMNNAME_SelfComments_1);
	}

	/** SelfRating AD_Reference_ID=1000066 */
	public static final int SELFRATING_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String SELFRATING_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String SELFRATING_AEqFarExceedsExpectationsFEE = "5";
	/** Set SelfRating.
		@param SelfRating SelfRating	  */
	public void setSelfRating (String SelfRating)
	{

		if (SelfRating == null || SelfRating.equals("0") || SelfRating.equals("1") || SelfRating.equals("2") || SelfRating.equals("3") || SelfRating.equals("4") || SelfRating.equals("5")); else throw new IllegalArgumentException ("SelfRating Invalid value - " + SelfRating + " - Reference_ID=1000066 - 1 - 2 - 3 - 4 - 5");
		if (SelfRating != null && SelfRating.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			SelfRating = SelfRating.substring(0, 3);
		}
		set_Value (COLUMNNAME_SelfRating, SelfRating);
	}

	/** Get SelfRating.
		@return SelfRating	  */
	public String getSelfRating () 
	{
		return (String)get_Value(COLUMNNAME_SelfRating);
	}

	/** SelfRating_1 AD_Reference_ID=1000066 */
	public static final int SELFRATING_1_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING_1_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING_1_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING_1_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String SELFRATING_1_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String SELFRATING_1_AEqFarExceedsExpectationsFEE = "5";
	/** Set SelfRating_1.
		@param SelfRating_1 SelfRating_1	  */
	public void setSelfRating_1 (String SelfRating_1)
	{

		if (SelfRating_1 == null || SelfRating_1.equals("0") || SelfRating_1.equals("1") || SelfRating_1.equals("2") || SelfRating_1.equals("3") || SelfRating_1.equals("4") || SelfRating_1.equals("5")); else throw new IllegalArgumentException ("SelfRating_1 Invalid value - " + SelfRating_1 + " - Reference_ID=1000066 - 1 - 2 - 3 - 4 - 5");
		if (SelfRating_1 != null && SelfRating_1.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			SelfRating_1 = SelfRating_1.substring(0, 3);
		}
		set_Value (COLUMNNAME_SelfRating_1, SelfRating_1);
	}

	/** Get SelfRating_1.
		@return SelfRating_1	  */
	public String getSelfRating_1 () 
	{
		return (String)get_Value(COLUMNNAME_SelfRating_1);
	}

	/** Set Target.
		@param Target Target	  */
	public void setTarget (String Target)
	{
		if (Target == null)
			throw new IllegalArgumentException ("Target is mandatory.");
		
		if (Target.length() > 500)
		{
			log.warning("Length > 500 - truncated");
			Target = Target.substring(0, 500);
		}
		set_Value (COLUMNNAME_Target, Target);
	}

	/** Get Target.
		@return Target	  */
	public String getTarget () 
	{
		return (String)get_Value(COLUMNNAME_Target);
	}

	/** Set T_KPIGoalAssessment.
		@param T_KPIGoalAssessment_ID T_KPIGoalAssessment	  */
	public void setT_KPIGoalAssessment_ID (int T_KPIGoalAssessment_ID)
	{
		if (T_KPIGoalAssessment_ID < 1)
			 throw new IllegalArgumentException ("T_KPIGoalAssessment_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_KPIGoalAssessment_ID, Integer.valueOf(T_KPIGoalAssessment_ID));
	}

	/** Get T_KPIGoalAssessment.
		@return T_KPIGoalAssessment	  */
	public int getT_KPIGoalAssessment_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_KPIGoalAssessment_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_T_KPIKeyArea getT_KPIKeyArea() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_T_KPIKeyArea.Table_Name);
        I_T_KPIKeyArea result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_T_KPIKeyArea)constructor.newInstance(new Object[] {getCtx(), new Integer(getT_KPIKeyArea_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set T_KPIKeyArea.
		@param T_KPIKeyArea_ID T_KPIKeyArea	  */
	public void setT_KPIKeyArea_ID (int T_KPIKeyArea_ID)
	{
		if (T_KPIKeyArea_ID < 1) 
			set_Value (COLUMNNAME_T_KPIKeyArea_ID, null);
		else 
			set_Value (COLUMNNAME_T_KPIKeyArea_ID, Integer.valueOf(T_KPIKeyArea_ID));
	}

	/** Get T_KPIKeyArea.
		@return T_KPIKeyArea	  */
	public int getT_KPIKeyArea_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_KPIKeyArea_ID);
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
		if (Value == null)
			throw new IllegalArgumentException ("Value is mandatory.");

		if (Value.length() > 40)
		{
			log.warning("Length > 40 - truncated");
			Value = Value.substring(0, 40);
		}
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}

	/** Set Weight.
		@param Weight 
		Weight of a product
	  */
	public void setWeight (BigDecimal Weight)
	{
		if (Weight == null)
			throw new IllegalArgumentException ("Weight is mandatory.");
		set_Value (COLUMNNAME_Weight, Weight);
	}

	/** Get Weight.
		@return Weight of a product
	  */
	public BigDecimal getWeight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	//============by ayesha @27mar2023

	/** Set ApraiserComments_2.
		@param ApraiserComments_2 ApraiserComments_2	  */
	public void setApraiserComments_2 (String ApraiserComments_2)
	{

		if (ApraiserComments_2 != null && ApraiserComments_2.length() > 500)
		{
			log.warning("Length > 500 - truncated");
			ApraiserComments_2 = ApraiserComments_2.substring(0, 500);
		}
		set_Value (COLUMNNAME_ApraiserComments_2, ApraiserComments_2);
	}

	/** Get ApraiserComments_2.
		@return ApraiserComments_2	  */
	public String getApraiserComments_2 () 
	{
		return (String)get_Value(COLUMNNAME_ApraiserComments_2);
	}
	

	/** Set Mark_2.
		@param Mark_2 Mark_2	  */
	public void setMark_2 (BigDecimal Mark_2)
	{
		set_Value (COLUMNNAME_Mark_2, Mark_2);
	}

	/** Get Mark_2.
		@return Mark_2	  */
	public BigDecimal getMark_2 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Mark_2);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set ApraiserRating_2.
	@param ApraiserRating_2 ApraiserRating_2	  */
	public void setApraiserRating_2 (String ApraiserRating_2)
	{
	
		if (ApraiserRating_2 == null || ApraiserRating_2.equals("0") || ApraiserRating_2.equals("1") || ApraiserRating_2.equals("2") || ApraiserRating_2.equals("3") || ApraiserRating_2.equals("4") || ApraiserRating_2.equals("5")); else throw new IllegalArgumentException ("ApraiserRating_2 Invalid value - " + ApraiserRating_2 + " - Reference_ID=1000066 - 1 - 2 - 3 - 4 - 5");
		if (ApraiserRating_2 != null && ApraiserRating_2.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			ApraiserRating_2 = ApraiserRating_2.substring(0, 3);
		}
		set_Value (COLUMNNAME_ApraiserRating_2, ApraiserRating_2);
	}
	
	/** Get ApraiserRating_2.
		@return ApraiserRating_2	  */
	public String getApraiserRating_2 () 
	{
		return (String)get_Value(COLUMNNAME_ApraiserRating_2);
	}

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

	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String REVIEWERRATING_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String REVIEWERRATING_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String REVIEWERRATING_CEqMeetsExpectationsME = "3";
	/** B=Fully Meet Expectations = 4 */
	public static final String REVIEWERRATING_BEqFullyMeetExpectations = "4";
	/** A=Exceeds Expectations = 5 */
	public static final String REVIEWERRATING_AEqExceedsExpectations = "5";
	/** F= Does not Meet Expectation = 0 */
	public static final String REVIEWERRATING_FEqDoesNotMeetExpectation = "0";
	/** Set ReviewerRating.
		@param ReviewerRating ReviewerRating	  */
	public void setReviewerRating (String ReviewerRating)
	{

		set_Value (COLUMNNAME_ReviewerRating, ReviewerRating);
	}

	/** Get ReviewerRating.
		@return ReviewerRating	  */
	public String getReviewerRating () 
	{
		return (String)get_Value(COLUMNNAME_ReviewerRating);
	}
	

	/** Set Percent.
		@param Percent 
		Percentage
	  */
	public void setPercent (BigDecimal Percent)
	{
		set_Value (COLUMNNAME_Percent, Percent);
	}

	/** Get Percent.
		@return Percentage
	  */
	public BigDecimal getPercent () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Percent);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	//end
}

