
package ma.dental_ops;

import ma.dental_ops.repository.jdbcMySql.*;
import ma.dental_ops.service.implementation.OrdonnanceServiceImpl;
import ma.dental_ops.ui.controller.OrdonnanceController;
import ma.dental_ops.ui.view.OrdonnanceView;

import javax.swing.SwingUtilities;

public class TestOrdonnanceView {

    public static void main(String[] args) {

        OrdonnanceRepositoryImpl ordonnanceRepo =
                new OrdonnanceRepositoryImpl();

        OrdonnanceMedicamentRepositoryImpl ligneRepo =
                new OrdonnanceMedicamentRepositoryImpl();

        MedicamentRepositoryImpl medicamentRepo =
                new MedicamentRepositoryImpl();

        OrdonnanceServiceImpl service = new OrdonnanceServiceImpl(
                ordonnanceRepo,
                ligneRepo,
                medicamentRepo
        );

        OrdonnanceController controller = new OrdonnanceController(
                service,
                medicamentRepo
        );

        SwingUtilities.invokeLater(() ->
                new OrdonnanceView(controller).setVisible(true)
        );
    }
}
