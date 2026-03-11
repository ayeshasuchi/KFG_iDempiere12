package org.sysnova.webui.factory;

import org.compiere.util.CLogger;
import org.compiere.util.Env;

public class MaterialMovementWithTransitWH {

	public static CLogger log = CLogger.getCLogger(MaterialMovementWithTransitWH.class);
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
