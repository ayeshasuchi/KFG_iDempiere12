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

/** Generated Interface for LT_SampleRegistration
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_LT_SampleRegistration 
{

    /** TableName=LT_SampleRegistration */
    public static final String Table_Name = "LT_SampleRegistration";

    /** AD_Table_ID=1000002 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name Date1 */
    public static final String COLUMNNAME_Date1 = "Date1";

	/** Set Date.
	  * Date when business is not conducted
	  */
	public void setDate1 (Timestamp Date1);

	/** Get Date.
	  * Date when business is not conducted
	  */
	public Timestamp getDate1();

    /** Column name ListDetails */
    public static final String COLUMNNAME_ListDetails = "ListDetails";

	/** Set List Details.
	  * List document details
	  */
	public void setListDetails (String ListDetails);

	/** Get List Details.
	  * List document details
	  */
	public String getListDetails();

    /** Column name LT_SampleRegistration_ID */
    public static final String COLUMNNAME_LT_SampleRegistration_ID = "LT_SampleRegistration_ID";

	/** Set LT_SampleRegistration	  */
	public void setLT_SampleRegistration_ID (int LT_SampleRegistration_ID);

	/** Get LT_SampleRegistration	  */
	public int getLT_SampleRegistration_ID();

    /** Column name LT_SampleRegistrationLine_ID */
    public static final String COLUMNNAME_LT_SampleRegistrationLine_ID = "LT_SampleRegistrationLine_ID";

	/** Set LT_SampleRegistrationLine_ID	  */
	public void setLT_SampleRegistrationLine_ID (BigDecimal LT_SampleRegistrationLine_ID);

	/** Get LT_SampleRegistrationLine_ID	  */
	public BigDecimal getLT_SampleRegistrationLine_ID();
	
	
    /** Column name LT_SampleRegistrationLine_ID */
    public static final String COLUMNNAME_T_MPF_Registration_ID = "T_MPF_Registration_ID";

	/** Set LT_SampleRegistrationLine_ID	  */
	public void setT_MPF_Registration_ID (int T_MPF_Registration_ID);

	/** Get LT_SampleRegistrationLine_ID	  */
	public int getT_MPF_Registration_ID();
	
	

    /** Column name M_Product_ID */
    public static final String COLUMNNAME_M_Product_ID = "M_Product_ID";

	/** Set Product.
	  * Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID);

	/** Get Product.
	  * Product, Service, Item
	  */
	public int getM_Product_ID();

	public I_M_Product getM_Product() throws Exception;

    /** Column name No_Of_Sample */
    public static final String COLUMNNAME_No_Of_Sample = "No_Of_Sample";

	/** Set No_Of_Sample	  */
	public void setNo_Of_Sample (BigDecimal No_Of_Sample);

	/** Get No_Of_Sample	  */
	public BigDecimal getNo_Of_Sample();
	
	/** Column name No_Of_Sample */
    public static final String COLUMNNAME_Sample_Count = "Sample_Count";

	/** Set No_Of_Sample	  */
	public void setSample_Count (BigDecimal Sample_Count);

	/** Get No_Of_Sample	  */
	public BigDecimal getSample_Count();
	
	

    /** Column name PrintBarcode */
    public static final String COLUMNNAME_PrintBarcode = "PrintBarcode";

	/** Set PrintBarcode.
	  * PrintBarcode
	  */
	public void setPrintBarcode (String PrintBarcode);

	/** Get PrintBarcode.
	  * PrintBarcode
	  */
	public String getPrintBarcode();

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

	/** Set Process Now	  */
	public void setProcessing (boolean Processing);

	/** Get Process Now	  */
	public boolean isProcessing();

    /** Column name QCRecordNO */
    public static final String COLUMNNAME_QCRecordNO = "QCRecordNO";

	/** Set Q/A Record No 	  */
	public void setQCRecordNO (String QCRecordNO);

	/** Get Q/A Record No 	  */
	public String getQCRecordNO();

    /** Column name SampleQty */
    public static final String COLUMNNAME_SampleQty = "SampleQty";

	/** Set Sample Quantity	  */
	public void setSampleQty (BigDecimal SampleQty);

	/** Get Sample Quantity	  */
	public BigDecimal getSampleQty();

    /** Column name SampleType */
    public static final String COLUMNNAME_SampleType = "SampleType";

	/** Set SampleType	  */
	public void setSampleType (String SampleType);

	/** Get SampleType	  */
	public String getSampleType();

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
}
