
/******************************************************************************
 * Product: ADempiere ERP & CRM Smart Business Solution                       *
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
 * Copyright (C) 2003-2010 e-Evolution,SC. All Rights Reserved.               *
 * Contributor(s): Victor Perez www.e-evolution.com                           *
 *****************************************************************************/
package org.sysnova.webui.factory;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Properties;

import org.adempiere.webui.factory.IFormFactory;
import org.adempiere.webui.panel.ADForm;
import org.compiere.util.CLogger;
import org.compiere.util.Env;
import org.compiere.util.Msg;
/**
 * Business Logic to show the MRP Info
 * 
 * @author victor.perez@e-evolution.com, www.e-evolution.com
 */
public abstract class KfgTerrOfficerAssignment{

	public static CLogger log = CLogger.getCLogger(KfgTerrOfficerAssignment.class);
	/** Window No */
	public int m_WindowNo = 0;

	/** Master (owning) Window */
	public int p_WindowNo;
	/** Key Column Name */
	public String p_keyColumn;
	/** Enable more than one selection */
	public boolean p_multiSelection = true;
	/** Initial WHERE Clause */
	public String p_whereClause = "";

	/** Model Index of Key Column */
	public int m_keyColumnIndex = -1;
	/** OK pressed */
	/** Cancel pressed - need to differentiate between OK - Cancel - Exit */
	public boolean m_cancel = false;
	/** Result IDs */

	/** Layout of Grid */

	/** Main SQL Statement */
	public String m_sqlMain;
	/** Order By Clause */
	public String m_sqlAdd;

	/** Window Width */
	public final int INFO_WIDTH = 800;

	public int AD_Window_ID;

	private boolean isBaseLanguage = Env.getLanguage(Env.getCtx())
			.getBaseAD_Language()
			.compareTo(Env.getLoginLanguage(Env.getCtx()).getAD_Language()) == 0;

}