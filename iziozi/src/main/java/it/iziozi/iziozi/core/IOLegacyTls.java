/*
 * Copyright (c) 2014 Martino Lessio -
 * www.martinolessio.com
 * martino [at] iziozi [dot] org
 *
 *
 * This file is part of the IziOzi project.
 *
 * IziOzi is free software:
 * you can redistribute it and/or modify it under the terms of the GNU General Public
 * License as published by the Free Software Foundation, either version 3 of the License,
 * or (at your option) any later version.
 *
 * IziOzi is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with IziOzi.
 * If not, see http://www.gnu.org/licenses/.
 */

package it.iziozi.iziozi.core;

import android.content.Context;
import android.os.Build;
import android.util.Log;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

import it.iziozi.iziozi.R;

/**
 * Android up to 7.0 does not know the Let's Encrypt root certificates, so HTTPS sites that use
 * them can't be reached. On those versions the bundled ISRG roots are trusted in addition to the
 * system ones. Newer versions are left untouched.
 */
final class IOLegacyTls {

    private static final String TAG = "IOLegacyTls";

    private IOLegacyTls() {
    }

    static void install(Context context) {
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.N)
            return;

        try {
            CertificateFactory factory = CertificateFactory.getInstance("X.509");
            KeyStore extraRoots = KeyStore.getInstance(KeyStore.getDefaultType());
            extraRoots.load(null, null);

            int[] roots = {R.raw.isrg_root_x1, R.raw.isrg_root_x2};
            for (int i = 0; i < roots.length; i++) {
                InputStream in = context.getResources().openRawResource(roots[i]);
                try {
                    Certificate certificate = factory.generateCertificate(in);
                    extraRoots.setCertificateEntry("isrg" + i, certificate);
                } finally {
                    in.close();
                }
            }

            TrustManager[] managers = {new FallbackTrustManager(trustManagerFor(null), trustManagerFor(extraRoots))};
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, managers, null);
            HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
        } catch (Exception e) {
            // The system defaults stay in place
            Log.e(TAG, "Unable to add the bundled root certificates", e);
        }
    }

    private static X509TrustManager trustManagerFor(KeyStore keyStore) throws Exception {
        TrustManagerFactory factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        factory.init(keyStore);
        for (TrustManager manager : factory.getTrustManagers()) {
            if (manager instanceof X509TrustManager)
                return (X509TrustManager) manager;
        }
        throw new IllegalStateException("No X509TrustManager available");
    }

    /**
     * A chain is accepted only if the system roots or the bundled roots validate it.
     */
    private static final class FallbackTrustManager implements X509TrustManager {

        private final X509TrustManager mSystem;
        private final X509TrustManager mBundled;

        FallbackTrustManager(X509TrustManager system, X509TrustManager bundled) {
            mSystem = system;
            mBundled = bundled;
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            mSystem.checkClientTrusted(chain, authType);
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            try {
                mSystem.checkServerTrusted(chain, authType);
            } catch (CertificateException e) {
                mBundled.checkServerTrusted(chain, authType);
            }
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            X509Certificate[] system = mSystem.getAcceptedIssuers();
            X509Certificate[] bundled = mBundled.getAcceptedIssuers();
            X509Certificate[] all = new X509Certificate[system.length + bundled.length];
            System.arraycopy(system, 0, all, 0, system.length);
            System.arraycopy(bundled, 0, all, system.length, bundled.length);
            return all;
        }
    }
}
