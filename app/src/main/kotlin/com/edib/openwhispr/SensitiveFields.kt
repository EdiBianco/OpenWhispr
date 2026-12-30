package com.edib.openwhispr

import android.text.InputType

/** Where the overlay stays hidden: password fields, and every field in a
 * banking or payment app (the same rules Wispr Flow uses). */
object SensitiveFields {

    fun isPasswordInputType(inputType: Int): Boolean {
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return when (inputType and InputType.TYPE_MASK_CLASS) {
            InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            else -> false
        }
    }

    fun isBankingApp(packageName: String?): Boolean = packageName in BANKING_PACKAGES

    // Wispr Flow's list, plus Truist and Fidelity.
    private val BANKING_PACKAGES = setOf(
        "com.truist.mobile", "com.fidelity.android",
        "com.chase.sig.android", "com.bankofamerica.cashpromobile", "com.infonow.bofa",
        "com.wf.wellsfargomobile", "com.wellsFargo.ceomobile", "com.citi.citimobile",
        "com.usbank.mobilebanking", "com.pnc.ecommerce.mobile", "com.tdbank", "com.konylabs.capitalone",
        "com.ally.MobileBanking", "com.americanexpress.android.acctsvcs.us", "com.discoverfinancial.mobile",
        "com.usaa.mobile.android.usaa", "com.navyfederal.android", "com.schwab.mobile", "com.huntington.m",
        "com.key.android", "com.mfoundry.mb.android.mt.citizens", "com.bbt.myfi", "com.suntrust.mobilebanking",
        "com.regions.mobbanking", "com.fifththird.android.mb", "com.bmoharris.digital", "us.hsbc.hsbcus",
        "com.mtb.mbanking.sc.retail.prod", "com.onedebit.chime", "com.venmo", "com.sofi.mobile",
        "com.varomoney.bank", "com.axos.udb", "com.quonticbank.android", "com.paypal.android.p2pmobile",
        "com.squareup.cash", "com.google.android.apps.walletnfcrel", "com.mercury.bank", "com.sovereign.santander",
        "com.hsbc.hsbcuk", "uk.co.hsbc.hsbcukmobilebanking", "com.hsbc.hsbcnet", "com.htsu.hsbcpersonalbanking",
        "com.barclays.android.barclaysmobilebanking", "com.rbs.mobile.android.natwest", "com.rbs.mobile.android.rbs",
        "com.grppl.android.shell.BOS", "com.grppl.android.shell.halifax", "com.grppl.android.shell.CMBlloworlds",
        "com.grppl.android.shell.CMBlloydsTSB73", "com.grppl.android.shell.CMBlloworld",
        "uk.co.santander.santanderUK", "uk.co.santander.businessbankingUK", "uk.co.tsb.newmobilebank",
        "com.starlingbank.android", "com.monzo.android", "com.tideplatform.banking", "com.rbc.mobile.android",
        "com.td", "com.bmo.mobile", "com.scotiabank.banking", "com.cibc.android.mobi", "com.commbank.netbank",
        "anz.android", "org.westpac.bank", "au.com.nab.mobile", "com.db.pwcc.dbmobile", "com.ing.mobile",
        "net.bnpparibas.mescomptes", "es.bancosantander.apps", "com.revolut.revolut", "com.revolut.business",
        "de.number26.android", "com.transferwise.android", "eu.qonto.qonto", "com.bbva.bbvacontigo",
        "com.kbc.mobile.android.phone.kbc", "com.kbc.mobile.android.phone.kbcbrussels",
        "com.kbc.mobile.android.phone.cbc", "com.boursorama.android.clients", "com.latuabancaperandroid",
        "co.tide.tideplatform.eu", "com.airwallex", "in.hsbc.hsbcindia", "com.sbi.SBIFreedomPlus",
        "com.snapwork.hdfc", "com.hdfcbank.mbanking", "com.hdfcbank.payzapp", "com.csam.icici.bank.imobile",
        "com.axis.mobile", "com.msf.kbank.mobile", "com.kotak.bank.mobile",
        "com.kotak811mobilebankingapp.instantsavingsupiscanandpayrecharge", "com.sbi.lotusintouch", "com.bob.app",
        "in.pnb.pnbone", "com.unionbankofindia.ubmobile", "com.canara.canarabank", "com.idfcfirstbank.banking",
        "com.boi.bankofindia", "com.indusind.mobile", "com.yesbank.iris", "com.federalbank.fedmobile",
        "com.idbi.go.mobile", "com.indianbank.mobile", "com.lcode.cbimobile", "com.iob.mobile", "com.uco.mobile",
        "com.bandhan.bank", "net.one97.paytm", "com.paytmbank.mobile", "com.phonepe.app", "com.phonepe.app.business",
        "com.myairtelapp", "com.naviapp", "com.google.android.apps.nbu.paisa.user", "co.tide.tideplatform.in",
        "hk.com.hsbc.hsbchkmobilebanking", "com.dbs.sg.dbsmbanking", "com.dbs.dbspaylah", "com.dbs.hk.iwealthhk",
        "com.dbs.in.digitalbank", "com.ocbc.mobile", "com.uob.mighty", "com.maybank2u.life", "sg.maybank.mae",
        "id.co.bri.brimo", "com.hangseng.rbmobile", "com.hangseng.cmbmobileapp", "jp.co.smbc.direct",
        "jp.mufg.bk.applisp.app", "com.nu.production", "br.com.intermedium", "com.c6bank.app",
        "com.mercadopago.wallet", "ar.com.bancar.uala", "com.nequi.MobileApp", "com.bancomer.mbanking",
        "za.co.fnb.connect.rmbpb",
    )
}
