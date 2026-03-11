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
package org.sysnova.model;

import java.math.BigDecimal;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for KFG_Sms
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_KFG_Sms 
{

    /** TableName=KFG_Sms */
    public static final String Table_Name = "KFG_Sms";

    /** AD_Table_ID=1000044 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name IsSent */
    public static final String COLUMNNAME_IsSent = "IsSent";

	/** Set IsSent	  */
	public void setIsSent (boolean IsSent);

	/** Get IsSent	  */
	public boolean isSent();

    /** Column name KFG_Sms_ID */
    public static final String COLUMNNAME_KFG_Sms_ID = "KFG_Sms_ID";

	/** Set Send sms to partner	  */
	public void setKFG_Sms_ID (int KFG_Sms_ID);

	/** Get Send sms to partner	  */
	public int getKFG_Sms_ID();

    /** Column name Not_After */
    public static final String COLUMNNAME_Not_After = "Not_After";

	/** Set Not_After.
	  * Additional Name
	  */
	public void setNot_After (String Not_After);

	/** Get Not_After.
	  * Additional Name
	  */
	public String getNot_After();

    /** Column name Not_Before */
    public static final String COLUMNNAME_Not_Before = "Not_Before";

	/** Set Not_Before.
	  * Alphanumeric identifier of the entity
	  */
	public void setNot_Before (String Not_Before);

	/** Get Not_Before.
	  * Alphanumeric identifier of the entity
	  */
	public String getNot_Before();

    /** Column name PhoneNumber */
    public static final String COLUMNNAME_PhoneNumber = "PhoneNumber";

	/** Set Phone Number	  */
	public void setPhoneNumber (String PhoneNumber);

	/** Get Phone Number	  */
	public String getPhoneNumber();

    /** Column name Processed */
    public static final String COLUMNNAME_Processed = "Processed";

	/** Set Processed.
	  * The document has been processed
	  */
	public void setProcessed (boolean Processed);

	/** Get Processed.
	  * The document has been processed
	  */
	public boolean isProcessed();

    /** Column name Processing */
    public static final String COLUMNNAME_Processing = "Processing";

	/** Set Send Message	  */
	public void setProcessing (boolean Processing);

	/** Get Send Message	  */
	public boolean isProcessing();

    /** Column name SMS_ID */
    public static final String COLUMNNAME_SMS_ID = "SMS_ID";

	/** Set SMS ID	  */
	public void setSMS_ID (int SMS_ID);

	/** Get SMS ID	  */
	public int getSMS_ID();

    /** Column name TextMsg */
    public static final String COLUMNNAME_TextMsg = "TextMsg";

	/** Set Text Message.
	  * Text Message
	  */
	public void setTextMsg (String TextMsg);

	/** Get Text Message.
	  * Text Message
	  */
	public String getTextMsg();
}
