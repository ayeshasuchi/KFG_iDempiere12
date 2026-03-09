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
import java.sql.Timestamp;

import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_EmailBox
 */
public interface I_T_EmailBox
{

    /** TableName=T_EmailBox */
    public static final String Table_Name = "T_EmailBox";

    /** AD_Table_ID=1000030 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    

    /** Column name Type */
    public static final String COLUMNNAME_Type = "Type";

	/** Set Type	  */
	public void setType (String Type);

	/** Get Type	  */
	public String getType();

    /** Column name Text */
    public static final String COLUMNNAME_Text = "Text";

	/** Set Text */
	public void setText (String Text);

	/** Get Text	  */
	public String getText();

    /** Column name EMail */
    public static final String COLUMNNAME_EMail = "EMail";

	/** Set EMail. */
	public void setEMail (String EMail);

	/** EMail.
	  *
	  */
	public String getEMail();

    /** Column name estimatedSales */
    public static final String COLUMNNAME_Record_ID = "Record_ID";

	/** Set Record_ID	  */
	public void setRecord_ID (int Record_ID);

	/** Get Record_ID	  */
	public int getRecord_ID();

    /** Column name processed_api */
    public static final String COLUMNNAME_processed_api = "processed_api";

	/** Set processed_api */
	public void setprocessed_api (boolean processed_api);

	/** Get processed_api	  */
	public boolean processed_api();

    /** Column name ErrorMsg */
    public static final String COLUMNNAME_ErrorMsg = "ErrorMsg";

	/** Set Mobile Number.
	  * Mobile Number
	  */
	public void setErrorMsg (String ErrorMsg);

	/** Get Mobile Number.
	  * Mobile Number
	  */
	public String getErrorMsg();

    /** Column name T_EmailBox_ID */
    public static final String COLUMNNAME_T_EmailBox_ID = "T_EmailBox_ID";

	/** Set T_EmailBox	  */
	public void setT_EmailBox_ID (int T_EmailBox_ID);

	/** Get T_EmailBox	  */
	public int getT_EmailBox_ID();
	
	 /** Column name AD_User_ID */
    public static final String COLUMNNAME_AD_User_ID = "AD_User_ID";

	/** Set AD_User_ID	  */
	public void setAD_User_ID (int AD_User_ID);

	/** Get AD_User_ID	  */
	public int getAD_User_ID();

    /** Column name IsHtml */
    public static final String COLUMNNAME_IsHtml = "IsHtml";

	/** Set IsHtml	  */
	public void setIsHtml (boolean IsHtml);

	/** Get IsHtml	  */
	public boolean IsHtml();
	
    /** Column name Subject */
    public static final String COLUMNNAME_Subject = "Subject";

	/** Set Subject	  */
	public void setSubject (String Subject);

	/** Get Subject	  */
	public String getSubject();
	
	   /** Column name processedDate */
    public static final String COLUMNNAME_processedDate = "processedDate";

	/** Get processedDate.
	  * Date this record was processedDate
	  */
	public Timestamp getprocessedDate();
}
