package org.jeecg.exterior.util;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.X509TrustManager;

public class CmTxTrustManager implements X509TrustManager
{
    private static volatile CmTxTrustManager instance;
    private SSLSocketFactory sslFactory;

    @Override
    public void checkClientTrusted(X509Certificate[] x509Certificates, String s) throws CertificateException
    {

    }

    @Override
    public void checkServerTrusted(X509Certificate[] x509Certificates, String s) throws CertificateException
    {

    }

    @Override
    public X509Certificate[] getAcceptedIssuers()
    {
        return new X509Certificate[0];
    }

    public SSLSocketFactory getSSLSocketFactory()
    {
        return this.sslFactory;
    }

    private CmTxTrustManager()
    {
    }

    public static CmTxTrustManager instance() throws NoSuchAlgorithmException, KeyManagementException
    {
        if (instance == null)
        {
            synchronized (CmTxTrustManager.class)
            {
                if (instance == null)
                {
                    instance = new CmTxTrustManager();
                    SSLContext sc = SSLContext.getInstance("TLSv1.2");
                    sc.init(null, new CmTxTrustManager[] { instance }, null);
                    instance.sslFactory = sc.getSocketFactory();
                }
            }
        }
        return instance;
    }
}
