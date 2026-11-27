package com.mycompany.mskproduction.config;

import org.hibernate.dialect.DatabaseVersion;
import org.hibernate.dialect.Dialect;
import org.hibernate.dialect.MariaDBDialect;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolver;

/**
 * Penentu dialek Hibernate untuk server MariaDB.
 *
 * <p>Driver MySQL melaporkan MariaDB dengan versi kompatibilitas
 * {@code 5.5.5-10.4.32-MariaDB}. Angka {@code 5.5.5} adalah versi yang dipalsukan
 * agar klien MySQL lama tetap mau terhubung, sedangkan versi MariaDB yang
 * sebenarnya ada di belakangnya. Bila Hibernate memakai angka pertama, ia
 * mengira server belum didukung dan menampilkan peringatan
 * {@code HHH000511}.</p>
 *
 * <p>Resolver ini membaca versi asli dari
 * {@link DialectResolutionInfo#getDatabaseVersion()}, lalu mengembalikan
 * {@link MariaDBDialect} dengan versi yang benar. Untuk server MySQL biasa
 * method ini mengembalikan {@code null} sehingga Hibernate memakai dialek
 * bawaannya. Kelas ini didaftarkan lewat properti
 * {@code hibernate.dialect_resolvers} di {@link HibernateConfig}.</p>
 */
public class DialekMariaDbResolver implements DialectResolver {

    private static final long serialVersionUID = 1L;

    @Override
    public Dialect resolveDialect(DialectResolutionInfo info) {
        String versi = info.getDatabaseVersion();
        if (versi == null || !versi.toLowerCase().contains("mariadb")) {
            // Bukan MariaDB: biarkan Hibernate memilih dialek sendiri.
            return null;
        }

        DatabaseVersion versiMaria = bacaVersi(versi);
        if (versiMaria == null) {
            // Versi tidak terbaca: pakai dialek MariaDB tanpa nomor versi.
            return new MariaDBDialect();
        }
        return new MariaDBDialect(versiMaria);
    }

    /**
     * Mengambil nomor versi MariaDB dari teks seperti
     * {@code 5.5.5-10.4.32-MariaDB} atau {@code 10.11.6-MariaDB-log}.
     *
     * @return versi hasil pembacaan, atau {@code null} bila tidak ada angka
     *         yang dapat diurai
     */
    private DatabaseVersion bacaVersi(String teks) {
        // Bagian "5.5.5-" adalah versi kompatibilitas MySQL; nomor setelahnya
        // adalah versi MariaDB yang sebenarnya.
        String sisa = teks;
        int tandaHubung = teks.indexOf('-');
        if (tandaHubung >= 0 && teks.substring(0, tandaHubung).matches("\\d+(\\.\\d+)*")) {
            sisa = teks.substring(tandaHubung + 1);
        }

        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("(\\d+)\\.(\\d+)(?:\\.(\\d+))?")
                .matcher(sisa);
        if (!matcher.find()) {
            return null;
        }

        int mayor = Integer.parseInt(matcher.group(1));
        int minor = Integer.parseInt(matcher.group(2));
        int patch = matcher.group(3) == null ? 0 : Integer.parseInt(matcher.group(3));
        return DatabaseVersion.make(mayor, minor, patch);
    }
}
