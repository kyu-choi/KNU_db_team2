package Team2.Web;

import Team2.Global.DatabasePool;
import Team2.Repository.LoanRepository;
import Team2.Repository.MembershipRepository;
import Team2.Repository.NoticeRepository;
import Team2.Repository.PenaltyRepository;
import Team2.Repository.ReservationRepository;
import Team2.Repository.ResourceRepository;
import Team2.Repository.ReturnPhotoRepository;
import Team2.Repository.RestrictionRepository;
import Team2.Repository.UnitRepository;
import Team2.Repository.UserRepository;
import Team2.Service.LoanService;
import Team2.Service.MembershipService;
import Team2.Service.NoticeService;
import Team2.Service.PenaltyService;
import Team2.Service.ReservationService;
import Team2.Service.ResourceService;
import Team2.Service.ReturnPhotoService;
import Team2.Service.RestrictionService;
import Team2.Service.UnitService;
import Team2.Service.UserService;

/**
 * 웹 애플리케이션에서 공유할 DatabasePool과 Service를 생성하고 보관한다.
 * 요청별 사용자 상태는 보관하지 않는다.
 */
public final class WebAppContainer {

    public static final String CONTEXT_ATTRIBUTE = WebAppContainer.class.getName();

    private final DatabasePool databasePool;
    private final MembershipService membershipService;
    private final UnitService unitService;
    private final NoticeService noticeService;
    private final RestrictionService restrictionService;
    private final PenaltyService penaltyService;
    private final ResourceService resourceService;
    private final LoanService loanService;
    private final UserService userService;
    private final ReservationService reservationService;
    private final ReturnPhotoRepository returnPhotoRepository;
    private final ReturnPhotoService returnPhotoService;

    private WebAppContainer(
            DatabasePool databasePool,
            MembershipService membershipService,
            UnitService unitService,
            NoticeService noticeService,
            RestrictionService restrictionService,
            PenaltyService penaltyService,
            ResourceService resourceService,
            LoanService loanService,
            UserService userService,
            ReservationService reservationService,
            ReturnPhotoRepository returnPhotoRepository,
            ReturnPhotoService returnPhotoService) {
        this.databasePool = databasePool;
        this.membershipService = membershipService;
        this.unitService = unitService;
        this.noticeService = noticeService;
        this.restrictionService = restrictionService;
        this.penaltyService = penaltyService;
        this.resourceService = resourceService;
        this.loanService = loanService;
        this.userService = userService;
        this.reservationService = reservationService;
        this.returnPhotoRepository = returnPhotoRepository;
        this.returnPhotoService = returnPhotoService;
    }

    public static WebAppContainer initialize(String databaseUrl, String databaseUser, String databasePassword) {
        DatabasePool databasePool = new DatabasePool(databaseUrl, databaseUser, databasePassword);

        if (!databasePool.init()) {
            databasePool.closeAll();
            throw new IllegalStateException("DatabasePool 초기화에 실패했습니다.");
        }

        try {
            UnitRepository unitRepository = new UnitRepository();
            NoticeRepository noticeRepository = new NoticeRepository();
            RestrictionRepository restrictionRepository = new RestrictionRepository();
            PenaltyRepository penaltyRepository = new PenaltyRepository();
            ResourceRepository resourceRepository = new ResourceRepository();
            MembershipRepository membershipRepository = new MembershipRepository();
            LoanRepository loanRepository = new LoanRepository();
            ReservationRepository reservationRepository = new ReservationRepository();
            UserRepository userRepository = new UserRepository();
            ReturnPhotoRepository returnPhotoRepository = new ReturnPhotoRepository();

            MembershipService membershipService = new MembershipService(
                    databasePool, userRepository, unitRepository, membershipRepository);
            UnitService unitService = new UnitService(
                    databasePool, unitRepository, membershipRepository);
            NoticeService noticeService = new NoticeService(
                    databasePool, noticeRepository, unitRepository, membershipService, membershipRepository);
            RestrictionService restrictionService = new RestrictionService(
                    databasePool, restrictionRepository, membershipService, membershipRepository);
            PenaltyService penaltyService = new PenaltyService(
                    databasePool, penaltyRepository, membershipService, membershipRepository);
            ResourceService resourceService = new ResourceService(
                    databasePool, membershipService, unitRepository, membershipRepository, resourceRepository);
            LoanService loanService = new LoanService(
                    databasePool, loanRepository, reservationRepository, membershipRepository);
            UserService userService = new UserService(databasePool, userRepository);
            ReservationService reservationService = new ReservationService(
                    databasePool,
                    membershipRepository,
                    resourceRepository,
                    reservationRepository,
                    restrictionRepository,
                    loanRepository);
            ReturnPhotoService returnPhotoService = new ReturnPhotoService(
                    databasePool, returnPhotoRepository);

            return new WebAppContainer(
                    databasePool,
                    membershipService,
                    unitService,
                    noticeService,
                    restrictionService,
                    penaltyService,
                    resourceService,
                    loanService,
                    userService,
                    reservationService,
                    returnPhotoRepository,
                    returnPhotoService);
        } catch (RuntimeException | Error exception) {
            databasePool.closeAll();
            throw exception;
        }
    }

    public void close() {
        databasePool.closeAll();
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

    public LoanService getLoanService() {
        return loanService;
    }

    public UserService getUserService() {
        return userService;
    }

    public ReservationService getReservationService() {
        return reservationService;
    }

    public ReturnPhotoRepository getReturnPhotoRepository() {
        return returnPhotoRepository;
    }

    public ReturnPhotoService getReturnPhotoService() {
        return returnPhotoService;
    }
}
