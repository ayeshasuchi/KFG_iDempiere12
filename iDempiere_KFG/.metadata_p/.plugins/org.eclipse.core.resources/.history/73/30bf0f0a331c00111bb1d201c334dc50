package org.sysnova.callout;

public class CalloutPaymentExt {

	/*
	 * Masud@Sysnova Restriction to IC Selection Dated: 15-Jun-2011
	 */
	public String bPartner(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		Integer C_BPartner_ID = (Integer) value;
		if (C_BPartner_ID == null || C_BPartner_ID.intValue() == 0)
			return "";
		MBPartner bp = new MBPartner(ctx, C_BPartner_ID, null);
		String AD_Role_Name = Env.getContext(ctx, "#AD_Role_Name");
		if (bp.getAD_OrgBP_ID_Int() > 0 && !AD_Role_Name.contains("Admin")) {
			mTab.fireDataStatusEEvent("Business Partner can't be Inter Company! Please change.", "", false);
			mTab.setValue("C_BPartner_ID", null);
		}

		return "";
	}
}
