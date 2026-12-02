package com.catshome.classJournal.di

import android.content.Context
import com.catshome.classJournal.AppDataBase
import com.catshome.classJournal.DAO.GroupsDAO
import com.catshome.classJournal.Group.GroupRepositorys.GroupRepositoryImpl
import com.catshome.classJournal.Group.GroupStorege.GroupStorage
import com.catshome.classJournal.Group.GroupStorege.RoomGroupStorage
import com.catshome.classJournal.PayList.PayDAO
import com.catshome.classJournal.PayList.PayRepositoryImpl
import com.catshome.classJournal.PayList.RoomPayStorage
import com.catshome.classJournal.Scheduler.SchedulerDAO
import com.catshome.classJournal.Scheduler.SchedulerRoomStorage
import com.catshome.classJournal.Visit.VisitDAO
import com.catshome.classJournal.Visit.VisitRepositoryImpl
import com.catshome.classJournal.Visit.VisitRoomStorage
import com.catshome.classJournal.child.ChildDAO
import com.catshome.classJournal.child.ChildGroupDAO
import com.catshome.classJournal.child.ChildGroupsRepositoryImpl
import com.catshome.classJournal.child.ChildRepositoryImpl
import com.catshome.classJournal.child.RoomChildStorage
import com.catshome.classJournal.domain.Child.ChildGroupRepository
import com.catshome.classJournal.domain.Child.ChildRepository
import com.catshome.classJournal.domain.Group.GroupRepository
import com.catshome.classJournal.domain.Group.Models.Group
import com.catshome.classJournal.domain.Pay.PayRepository
import com.catshome.classJournal.domain.Scheduler.SchedulerRepository
import com.catshome.classJournal.Scheduler.SchedulerRepositoryImpl
import com.catshome.classJournal.child.DocChild.ChildDocFileDAO
import com.catshome.classJournal.child.DocChild.DocChildStorage
import com.catshome.classJournal.domain.Visit.VisitRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DataModule {
    @Provides
    @Singleton
    fun provideVisitRepository(room: VisitRoomStorage): VisitRepository{
        return VisitRepositoryImpl(room)
    }
    @Provides
    @Singleton
    fun providePayRepository(room: RoomPayStorage): PayRepository{
        return PayRepositoryImpl(room)
    }
    @Provides
    @Singleton
    fun provideSchedulerRepository(room: SchedulerRoomStorage): SchedulerRepository{
        return SchedulerRepositoryImpl(room)
    }
    @Provides
    @Singleton
    fun provideSchedulerDAO(room: AppDataBase): SchedulerDAO{
        return room.schedulerDAO()
    }
    @Provides
    @Singleton
    fun provideChildRepository(@ApplicationContext context: Context, room: RoomChildStorage, docChildStorage: DocChildStorage): ChildRepository {

        return ChildRepositoryImpl(context,room,docChildStorage)
    }
    @Provides
    @Singleton
    fun provideGroupRepository(room: RoomGroupStorage): GroupRepository {
        return GroupRepositoryImpl(room)
   }
    @Provides
    @Singleton
    fun provideChildGroupRepository(childGroupDAO: ChildGroupDAO): ChildGroupRepository {
        return ChildGroupsRepositoryImpl(childGroupDAO)
    }
    @Provides
    @Singleton
    fun provideVisitDAO(room: AppDataBase): VisitDAO {
        return room.visitDAO()
    }
    @Provides
    @Singleton
    fun provideChildDAO(room: AppDataBase): ChildDAO{
        return room.childDAO()
    }

        @Provides
        @Singleton
    fun providePayDAO(room: AppDataBase): PayDAO{
        return room.payDAO()
    }

    @Provides
    @Singleton
    fun provideChildGroupDAO(room: AppDataBase): ChildGroupDAO{
        return room.childGroupDAO()
    }

    @Provides
    @Singleton
    fun provideGroupsDAO(room: AppDataBase): GroupsDAO {
        return room.groupsDAO()
    }

    @Provides
    @Singleton
    fun provideChildDocFileDAO(room: AppDataBase): ChildDocFileDAO {
        return room.childDocFileDAO()
    }
    @Provides
    @Singleton
    fun provideGroup() = Group()
    @Provides
    @Singleton
    fun provideGroupStorage(dao: GroupsDAO,group: Group): GroupStorage {
       //
         return RoomGroupStorage(dao, group )
    }
}