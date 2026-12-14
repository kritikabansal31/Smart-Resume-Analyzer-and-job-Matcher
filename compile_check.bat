@echo off
cd /d c:\Users\admin\OneDrive\Desktop\j
javac -cp lib\mysql-connector-j-26.10.0.jar -d out ^
  src\ApiServer.java ^
  src\Candidate.java ^
  src\CandidateDAO.java ^
  src\CSVExporter.java ^
  src\DatabaseConnection.java ^
  src\DatabaseSetup.java ^
  src\GenericPrinter.java ^
  src\Job.java ^
  src\JobDAO.java ^
  src\JobMatcher.java ^
  src\Main.java ^
  src\MatchResult.java ^
  src\MatchResultDAO.java ^
  src\NotificationBuffer.java ^
  src\NotificationConsumer.java ^
  src\NotificationLog.java ^
  src\NotificationProducer.java ^
  src\Person.java ^
  src\Printable.java ^
  src\Resume.java ^
  src\ResumeDAO.java ^
  src\ResumeParser.java
if %ERRORLEVEL% == 0 (
    echo COMPILE OK
) else (
    echo COMPILE FAILED with exit code %ERRORLEVEL%
)
