package org.sysnova.callout;

import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.adempiere.model.GridTabWrapper;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.I_A_Asset_Transfer;
import org.compiere.model.MAccount;
import org.compiere.model.MAssetAcct;
import org.compiere.model.MAssetTransfer;
import org.compiere.model.MTab;
import org.compiere.model.X_C_ValidCombination;
import org.compiere.util.CLogger;
import org.compiere.util.Env;
import org.sysnova.model.X_LT_Analysis;
import org.sysnova.model.X_LT_AnalysisLine;

public class CalloutA_Asset_TransferExt implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutA_Asset_TransferExt.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase(MAssetTransfer.Table_Name)) {
			if ((columnName.equalsIgnoreCase(MAssetTransfer.COLUMNNAME_AD_Org_ID))) {
				if (mField.getValue() != null) {
					if (value != null) {
						return OrgChange(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
		}

		return null;
	}

	static int AD_Org_ID = 0;

	/// added by shyamal on 28-06-2021: by changing org acct should new change
	public String OrgChange(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		Integer Org_ID = (Integer) value;
		if (Org_ID == null)
			return "";
		AD_Org_ID = Org_ID;

		//
		I_A_Asset_Transfer model = GridTabWrapper.create(mTab, I_A_Asset_Transfer.class);
		if (model.getA_Asset_ID() <= 0) {
			return "";
		}
		MAssetAcct acct = MAssetAcct.forA_Asset_ID(ctx, model.getC_AcctSchema_ID(), model.getA_Asset_ID(),
				model.getPostingType(), model.getDateAcct(), null);
		if (acct == null) {
			return "@NotFound@ @A_Asset_Acct_ID@";
		}

		X_C_ValidCombination vc1 = new X_C_ValidCombination(ctx, acct.getA_Asset_Acct(), null);
		MAccount Asset_Acct = MAccount.get(ctx, model.getAD_Client_ID(), AD_Org_ID, model.getC_AcctSchema_ID(),
				vc1.getAccount_ID(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

		X_C_ValidCombination vc2 = new X_C_ValidCombination(ctx, acct.getA_Accumdepreciation_Acct(), null);
		MAccount Accumdep_Acct = MAccount.get(ctx, model.getAD_Client_ID(), AD_Org_ID, model.getC_AcctSchema_ID(),
				vc2.getAccount_ID(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

		X_C_ValidCombination vc3 = new X_C_ValidCombination(ctx, acct.getA_Depreciation_Acct(), null);
		MAccount Depr_Acct = MAccount.get(ctx, model.getAD_Client_ID(), AD_Org_ID, model.getC_AcctSchema_ID(),
				vc3.getAccount_ID(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

		X_C_ValidCombination vc4 = new X_C_ValidCombination(ctx, acct.getA_Disposal_Revenue_Acct(), null);
		MAccount Disposal_Rev_Acct = MAccount.get(ctx, model.getAD_Client_ID(), AD_Org_ID, model.getC_AcctSchema_ID(),
				vc4.getAccount_ID(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

		X_C_ValidCombination vc5 = new X_C_ValidCombination(ctx, acct.getA_Disposal_Loss_Acct(), null);
		MAccount Disposal_Loss_Acct = MAccount.get(ctx, model.getAD_Client_ID(), AD_Org_ID, model.getC_AcctSchema_ID(),
				vc5.getAccount_ID(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

		///
		// Asset Acct
		model.setA_Asset_New_Acct(Asset_Acct.get_ID());
		// Accumulated Depreciation Account
		model.setA_Accumdepreciation_New_Acct(Accumdep_Acct.get_ID());
		// Depreciation Account
		model.setA_Depreciation_New_Acct(Depr_Acct.get_ID());
		// Disposal revenue
		model.setA_Disposal_Revenue_New_Acct(Disposal_Rev_Acct.get_ID());
		// Disposal Loss Account
		model.setA_Disposal_Loss_New_Acct(Disposal_Loss_Acct.get_ID());

		return "";
	}
}
