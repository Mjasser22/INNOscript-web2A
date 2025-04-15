#include "gestion_produit.h"
#include "ui_gestion_produit.h"

gestion_produit::gestion_produit(QWidget *parent)
    : QMainWindow(parent)
    , ui(new Ui::gestion_produit)
{
    ui->setupUi(this);
}

gestion_produit::~gestion_produit()
{
    delete ui;
}

