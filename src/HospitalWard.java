public class HospitalWard {
    public void admitPatient(String patientName) {
        System.out.println("Пациент " + patientName + " госпитализирован");
    }

    public void dischargePatient(int days) {
        System.out.println("Пациент выписан через " + days + " дней");
    }

    @RepeatCall(2)
    protected void performSurgery(Medicine medicine) {
        System.out.println("Проведена операция с препаратом: " + medicine);
    }

    @RepeatCall(3)
    protected void conductTherapy(String therapy, int sessions) {
        System.out.println("Терапия: " + therapy + ", сеансов: " + sessions);
    }

    protected void measureTemperature(double celsius) {
        System.out.println("Измерена температура: " + celsius + " °C");
    }

    @RepeatCall(2)
    private void administerInjection(int times, boolean sterile) {
        System.out.println("Сделано инъекций: " + times + ", стерильно: " + sterile);
    }

    @RepeatCall(4)
    private void recordVitals(char code, long patientId) {
        System.out.println("Записаны показатели. Код: " + code + ", ID пациента: " + patientId);
    }

    private void rest(int minutes) {
        System.out.println("Отдых " + minutes + " минут");
    }
}