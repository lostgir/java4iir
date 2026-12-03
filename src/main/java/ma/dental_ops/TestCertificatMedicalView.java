
package ma.dental_ops;

import ma.dental_ops.repository.jdbcMySql.CertificatMedicalRepositoryImpl;
import ma.dental_ops.service.implementation.CertificatMedicalServiceImpl;
import ma.dental_ops.ui.controller.CertificatMedicalController;
import ma.dental_ops.ui.view.CertificatMedicalView;

import javax.swing.SwingUtilities;

public class TestCertificatMedicalView {

    public static void main(String[] args) {

        CertificatMedicalRepositoryImpl repository =
                new CertificatMedicalRepositoryImpl();

        CertificatMedicalServiceImpl service =
                new CertificatMedicalServiceImpl(repository);

        CertificatMedicalController controller =
                new CertificatMedicalController(service);

        SwingUtilities.invokeLater(() ->
                new CertificatMedicalView(controller).setVisible(true)
        );
    }
}
