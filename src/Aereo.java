public class Aereo extends Envio {

    public Aereo(String c, String cl, double p, double d){
        super(c, cl, p, d);
    }

    public double calcularTarifa(){
        return (distancia * 5000) + (peso * 4000);
    }
}