/**********************************************************************
 * This file is part of Adempiere ERP Bazaar                          *
 * http://www.adempiere.org                                           *
 *                                                                    *
 * Copyright (C) Trifon Trifonov.                                     *
 * Copyright (C) Contributors                                         *
 *                                                                    *
 * This program is free software;
 you can redistribute it and/or      *
 * modify it under the terms of the GNU General Public License        *
 * as published by the Free Software Foundation;
 either version 2     *
 * of the License, or (at your option) any later version.             *
 *                                                                    *
 * This program is distributed in the hope that it will be useful,    *
 * but WITHOUT ANY WARRANTY;
 without even the implied warranty of     *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the       *
 * GNU General Public License for more details.                       *
 *                                                                    *
 * You should have received a copy of the GNU General Public License  *
 * along with this program;
 if not, write to the Free Software        *
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston,         *
 * MA 02110-1301, USA.                                                *
 *                                                                    *
 * Contributors:                                                      *
 * - Trifon Trifonov (trifonnt@users.sourceforge.net)                 *
 *                                                                    *
 * Sponsors:                                                          *
 * - Company (http://www.site.com)                                    *
 **********************************************************************/
package org.compiere.model;

import java.math.BigDecimal;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_KPIGoalAssessment
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_KPIGoalAssessment 
{

    /** TableName=T_KPIGoalAssessment */
    public static final String Table_Name = "T_KPIGoalAssessment";

    /** AD_Table_ID=1000110 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name ApraiserComments */
    public static final String COLUMNNAME_ApraiserComments = "ApraiserComments";

	/** Set ApraiserComments	  */
	public void setApraiserComments (String ApraiserComments);

	/** Get ApraiserComments	  */
	public String getApraiserComments();

    /** Column name ApraiserComments_1 */
    public static final String COLUMNNAME_ApraiserComments_1 = "ApraiserComments_1";

	/** Set ApraiserComments_1	  */
	public void setApraiserComments_1 (String ApraiserComments_1);

	/** Get ApraiserComments_1	  */
	public String getApraiserComments_1();

    /** Column name ApraiserRating */
    public static final String COLUMNNAME_ApraiserRating = "ApraiserRating";

	/** Set ApraiserRating	  */
	public void setApraiserRating (String ApraiserRating);

	/** Get ApraiserRating	  */
	public String getApraiserRating();

    /** Column name ApraiserRating_1 */
    public static final String COLUMNNAME_ApraiserRating_1 = "ApraiserRating_1";

	/** Set ApraiserRating_1	  */
	public void setApraiserRating_1 (String ApraiserRating_1);

	/** Get ApraiserRating_1	  */
	public String getApraiserRating_1();

    /** Column name Criteria */
    public static final String COLUMNNAME_Criteria = "Criteria";

	/** Set Criteria	  */
	public void setCriteria (String Criteria);

	/** Get Criteria	  */
	public String getCriteria();

    /** Column name Description */
    public static final String COLUMNNAME_Description = "Description";

	/** Set Description.
	  * Optional short description of the record
	  */
	public void setDescription (String Description);

	/** Get Description.
	  * Optional short description of the record
	  */
	public String getDescription();

    /** Column name Help */
    public static final String COLUMNNAME_Help = "Help";

	/** Set Comment/Help.
	  * Comment or Hint
	  */
	public void setHelp (String Help);

	/** Get Comment/Help.
	  * Comment or Hint
	  */
	public String getHelp();

    /** Column name IsRatingAllow */
    public static final String COLUMNNAME_IsRatingAllow = "IsRatingAllow";

	/** Set IsRatingAllow	  */
	public void setIsRatingAllow (boolean IsRatingAllow);

	/** Get IsRatingAllow	  */
	public boolean isRatingAllow();

    /** Column name Mark */
    public static final String COLUMNNAME_Mark = "Mark";

	/** Set Mark	  */
	public void setMark (BigDecimal Mark);

	/** Get Mark	  */
	public BigDecimal getMark();

    /** Column name Mark_1 */
    public static final String COLUMNNAME_Mark_1 = "Mark_1";

	/** Set Mark_1	  */
	public void setMark_1 (BigDecimal Mark_1);

	/** Get Mark_1	  */
	public BigDecimal getMark_1();

    /** Column name Name */
    public static final String COLUMNNAME_Name = "Name";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setName (String Name);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getName();

    /** Column name SelfComments */
    public static final String COLUMNNAME_SelfComments = "SelfComments";

	/** Set SelfComments	  */
	public void setSelfComments (String SelfComments);

	/** Get SelfComments	  */
	public String getSelfComments();

    /** Column name SelfComments_1 */
    public static final String COLUMNNAME_SelfComments_1 = "SelfComments_1";

	/** Set SelfComments_1	  */
	public void setSelfComments_1 (String SelfComments_1);

	/** Get SelfComments_1	  */
	public String getSelfComments_1();

    /** Column name SelfRating */
    public static final String COLUMNNAME_SelfRating = "SelfRating";

	/** Set SelfRating	  */
	public void setSelfRating (String SelfRating);

	/** Get SelfRating	  */
	public String getSelfRating();

    /** Column name SelfRating_1 */
    public static final String COLUMNNAME_SelfRating_1 = "SelfRating_1";

	/** Set SelfRating_1	  */
	public void setSelfRating_1 (String SelfRating_1);

	/** Get SelfRating_1	  */
	public String getSelfRating_1();

    /** Column name Target */
    public static final String COLUMNNAME_Target = "Target";

	/** Set Target	  */
	public void setTarget (String Target);

	/** Get Target	  */
	public String getTarget();

    /** Column name T_KPIGoalAssessment_ID */
    public static final String COLUMNNAME_T_KPIGoalAssessment_ID = "T_KPIGoalAssessment_ID";

	/** Set T_KPIGoalAssessment	  */
	public void setT_KPIGoalAssessment_ID (int T_KPIGoalAssessment_ID);

	/** Get T_KPIGoalAssessment	  */
	public int getT_KPIGoalAssessment_ID();

    /** Column name T_KPIKeyArea_ID */
    public static final String COLUMNNAME_T_KPIKeyArea_ID = "T_KPIKeyArea_ID";

	/** Set T_KPIKeyArea	  */
	public void setT_KPIKeyArea_ID (int T_KPIKeyArea_ID);

	/** Get T_KPIKeyArea	  */
	public int getT_KPIKeyArea_ID();

	public I_T_KPIKeyArea getT_KPIKeyArea() throws Exception;

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();

    /** Column name Weight */
    public static final String COLUMNNAME_Weight = "Weight";

	/** Set Weight.
	  * Weight of a product
	  */
	public void setWeight (BigDecimal Weight);

	/** Get Weight.
	  * Weight of a product
	  */
	public BigDecimal getWeight();
	
	//===========by ayesha @27mar2023

    /** Column name ApraiserComments_2 */
    public static final String COLUMNNAME_ApraiserComments_2 = "ApraiserComments_2";

	/** Set ApraiserComments_2	  */
	public void setApraiserComments_2 (String ApraiserComments_2);

	/** Get ApraiserComments_2	  */
	public String getApraiserComments_2();
	

    /** Column name Mark_2 */
    public static final String COLUMNNAME_Mark_2 = "Mark_2";

	/** Set Mark_2	  */
	public void setMark_2 (BigDecimal Mark_2);

	/** Get Mark_2	  */
	public BigDecimal getMark_2();
	
    /** Column name ApraiserRating_2 */
    public static final String COLUMNNAME_ApraiserRating_2 = "ApraiserRating_2";

	/** Set ApraiserRating_2	  */
	public void setApraiserRating_2 (String ApraiserRating_2);

	/** Get ApraiserRating_2	  */
	public String getApraiserRating_2();



    /** Column name ReviewerComments */
    public static final String COLUMNNAME_ReviewerComments = "ReviewerComments";

	/** Set ReviewerComments	  */
	public void setReviewerComments (String ReviewerComments);

	/** Get ReviewerComments	  */
	public String getReviewerComments();

    /** Column name ReviewerMark */
    public static final String COLUMNNAME_ReviewerMark = "ReviewerMark";

	/** Set ReviewerMark	  */
	public void setReviewerMark (BigDecimal ReviewerMark);

	/** Get ReviewerMark	  */
	public BigDecimal getReviewerMark();

    /** Column name ReviewerRating */
    public static final String COLUMNNAME_ReviewerRating = "ReviewerRating";

	/** Set ReviewerRating	  */
	public void setReviewerRating (String ReviewerRating);

	/** Get ReviewerRating	  */
	public String getReviewerRating();
	

    /** Column name Percent */
    public static final String COLUMNNAME_Percent = "Percent";

	/** Set Percent.
	  * Percentage
	  */
	public void setPercent (BigDecimal Percent);

	/** Get Percent.
	  * Percentage
	  */
	public BigDecimal getPercent();

	//end
}
