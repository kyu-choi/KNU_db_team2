package CUI.SystemMemory;

import Team2.Global.DatabasePool;
import Team2.Phase2.PhaseRepository;
import Team2.Phase2.PhaseService;
import Team2.Repository.LoanRepository;
import Team2.Repository.MembershipRepository;
import Team2.Repository.NoticeRepository;
import Team2.Repository.PenaltyRepository;
import Team2.Repository.ReservationRepository;
import Team2.Repository.ResourceRepository;
import Team2.Repository.RestrictionRepository;
import Team2.Repository.UnitRepository;
import Team2.Repository.UserRepository;
import Team2.Service.LoanService;
import Team2.Service.MembershipService;
import Team2.Service.NoticeService;
import Team2.Service.PenaltyService;
import Team2.Service.ReservationService;
import Team2.Service.ResourceService;
import Team2.Service.RestrictionService;
import Team2.Service.UnitService;
import Team2.Service.UserService;

public class AppContainer {
	
	private static AppContainer instance;
	public static AppContainer getInstance() {
		if(instance==null)
			instance=new AppContainer();
		
		return instance;
		
	}
	
	private final DatabasePool database;
	private final UnitRepository unitRepo;
	private final NoticeRepository noticeRepo;
	private final RestrictionRepository restrictionRepo;
	private final PenaltyRepository penaltyRepo;
	private final ResourceRepository resourceRepo;
	private final MembershipRepository membershipRepo;
	private final UserRepository userRepo; 
	private final LoanRepository loanRepo;
	private final ReservationRepository reservationRepo;
	
	private final MembershipService membershipService;
	private final UnitService unitService;
	private final NoticeService noticeService;
	private final RestrictionService restrictionService;
	private final PenaltyService penaltyService;
	private final ResourceService resourceService;
	private final LoanService loanService;
	private final UserService userService;
	private final ReservationService reservationService;
	
	

	private final PhaseRepository phaseRepogitory;
	private final PhaseService phaseService;
	
	
	


	public ReservationService getReservationService() {
		return reservationService;
	}

	public PhaseService getPhaseService() {
		return phaseService;
	}

	private final FormMemory formMemory;
	

	public FormMemory getFormMemory() {
		return formMemory;
	}

	public PhaseRepository getPhaseRepogitory() {
		return phaseRepogitory;
	}

	public DatabasePool getDatabase() {
		return database;
	}

	public UnitRepository getUnitRepo() {
		return unitRepo;
	}

	public LoanService getLoanService() {
		return loanService;
	}

	public LoanRepository getLoanRepo() {
		return loanRepo;
	}

	public ReservationRepository getReservationRepo() {
		return reservationRepo;
	}

	public NoticeRepository getNoticeRepo() {
		return noticeRepo;
	}

	public RestrictionRepository getRestrictionRepo() {
		return restrictionRepo;
	}

	public PenaltyRepository getPenaltyRepo() {
		return penaltyRepo;
	}

	public ResourceRepository getResourceRepo() {
		return resourceRepo;
	}

	public MembershipRepository getMembershipRepo() {
		return membershipRepo;
	}

	public MembershipService getMembershipService() {
		return membershipService;
	}

	public UnitService getUnitService() {
		return unitService;
	}

	public NoticeService getNoticeService() {
		return noticeService;
	}

	public RestrictionService getRestrictionService() {
		return restrictionService;
	}

	public PenaltyService getPenaltyService() {
		return penaltyService;
	}

	public ResourceService getResourceService() {
		return resourceService;
	}

	public UserService getUserService() {
		return userService;
	}
	public UserRepository getUserRepo() {
		return userRepo;
	}
	private AppContainer() {

		database = new DatabasePool("jdbc:oracle:thin:@localhost:1521:orcl", "ID", "비번");
		database.init();

		unitRepo = new UnitRepository();
		noticeRepo = new NoticeRepository();
		restrictionRepo = new RestrictionRepository();
		penaltyRepo = new PenaltyRepository();
		resourceRepo = new ResourceRepository();
		membershipRepo = new MembershipRepository();
		phaseRepogitory=new PhaseRepository();
		loanRepo = new LoanRepository();
		reservationRepo = new ReservationRepository();
		userRepo = new UserRepository();
		
		
		membershipService = new MembershipService(database, userRepo, unitRepo, membershipRepo);
		unitService = new UnitService(database,unitRepo, membershipRepo);
		noticeService = new NoticeService(database, noticeRepo, unitRepo, membershipService, membershipRepo);
		restrictionService = new RestrictionService(database, restrictionRepo, membershipService, membershipRepo);
		penaltyService = new PenaltyService(database, penaltyRepo, membershipService,membershipRepo);
		resourceService = new ResourceService(database, membershipService, unitRepo, membershipRepo, resourceRepo);
		loanService = new LoanService(database, loanRepo, reservationRepo, membershipRepo);
		userService = new UserService(database, userRepo);
		reservationService = new ReservationService(database, membershipRepo, resourceRepo, reservationRepo, restrictionRepo, loanRepo);
		phaseService = new PhaseService(database, phaseRepogitory);
		
		
		formMemory =new FormMemory();
	}


	
}
