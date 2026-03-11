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

/** Generated Interface for T_HR_PaySlip
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_HR_PaySlip 
{

    /** TableName=T_HR_PaySlip */
    public static final String Table_Name = "T_HR_PaySlip";

    /** AD_Table_ID=1000045 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AmountCr */
    public static final String COLUMNNAME_AmountCr = "AmountCr";

	/** Set Amount Credit	  */
	public void setAmountCr (BigDecimal AmountCr);

	/** Get Amount Credit	  */
	public BigDecimal getAmountCr();

    /** Column name AmountDr */
    public static final String COLUMNNAME_AmountDr = "AmountDr";

	/** Set Amount Debit	  */
	public void setAmountDr (BigDecimal AmountDr);

	/** Get Amount Debit	  */
	public BigDecimal getAmountDr();

    /** Column name ConceptCr */
    public static final String COLUMNNAME_ConceptCr = "ConceptCr";

	/** Set Credit Concept	  */
	public void setConceptCr (String ConceptCr);

	/** Get Credit Concept	  */
	public String getConceptCr();

    /** Column name ConceptDr */
    public static final String COLUMNNAME_ConceptDr = "ConceptDr";

	/** Set Debit Concept	  */
	public void setConceptDr (String ConceptDr);

	/** Get Debit Concept	  */
	public String getConceptDr();

    /** Column name HR_Concept_ID */
    public static final String COLUMNNAME_HR_Concept_ID = "HR_Concept_ID";

	/** Set Payroll Concept	  */
	public void setHR_Concept_ID (int HR_Concept_ID);

	/** Get Payroll Concept	  */
	public int getHR_Concept_ID();

	public org.eevolution.model.I_HR_Concept getHR_Concept() throws Exception;

    /** Column name HR_Movement_ID */
    public static final String COLUMNNAME_HR_Movement_ID = "HR_Movement_ID";

	/** Set Payroll Movement	  */
	public void setHR_Movement_ID (int HR_Movement_ID);

	/** Get Payroll Movement	  */
	public int getHR_Movement_ID();

	public org.eevolution.model.I_HR_Movement getHR_Movement() throws Exception;

    /** Column name HR_Process_ID */
    public static final String COLUMNNAME_HR_Process_ID = "HR_Process_ID";

	/** Set Payroll Process	  */
	public void setHR_Process_ID (int HR_Process_ID);

	/** Get Payroll Process	  */
	public int getHR_Process_ID();

	public org.eevolution.model.I_HR_Process getHR_Process() throws Exception;

    /** Column name T_HR_PaySlip_ID */
    public static final String COLUMNNAME_T_HR_PaySlip_ID = "T_HR_PaySlip_ID";

	/** Set Payroll PaySlip	  */
	public void setT_HR_PaySlip_ID (int T_HR_PaySlip_ID);

	/** Get Payroll PaySlip	  */
	public int getT_HR_PaySlip_ID();
}
