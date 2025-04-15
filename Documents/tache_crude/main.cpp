#include "gestion_produit.h"

#include <QApplication>

int main(int argc, char *argv[])
{
    QApplication a(argc, argv);
    gestion_produit w;
    w.show();
    return a.exec();
}
